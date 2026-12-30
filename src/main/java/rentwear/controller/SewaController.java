package rentwear.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.exception.BisnisException;
import rentwear.model.DataPengembalian;
import rentwear.model.ItemSewa;
import rentwear.model.PanduanUkuran;
import rentwear.model.Penyewaan;
import rentwear.model.Produk;
import rentwear.model.StatusSewa;
import rentwear.model.Transaksi;
import rentwear.model.UkuranPelanggan;

/**
 * PJ: Neila (FR-10, FR-11)
 * Halaman: riwayat.jsp (daftar sewa). Form pesan ada di produk-detail.jsp.
 *   POST /sewa         pesan (parameter produkId, ukuran, jumlah, mulai, selesai, lanjut)
 *   GET  /riwayat      riwayat sewa pelanggan
 *   POST /sewa/batal   batalkan (parameter id)
 */
@Controller
public class SewaController extends BaseController {

    @GetMapping("/riwayat")
    public String riwayat(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");
        req.setAttribute("daftar", untukTampilan(Penyewaan.riwayat(idPelanggan(req))));
        return tampil(req, "riwayat");
    }

    @PostMapping("/sewa")
    public String pesan(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");

        int idProduk = bacaAngka(req, "produkId");
        Produk produk = Produk.ambil(idProduk);
        if (produk == null) {
            throw new BisnisException("Produk tidak ditemukan.");
        }
        String halamanProduk = "/produk?id=" + idProduk;

        try {
            String ukuran = req.getParameter("ukuran");
            Penyewaan sewa = new Penyewaan(bacaTanggal(req, "mulai"), bacaTanggal(req, "selesai"));

            if (!sewa.tambahItem(produk, ukuran, bacaAngka(req, "jumlah"))) {
                galat(req, "Stok ukuran " + ukuran + " tidak cukup pada tanggal tersebut. Pilih tanggal, ukuran, atau jumlah lain.");
                return alihkan(halamanProduk);
            }

            // FR-09: ukuran yang tidak cocok diberi peringatan dulu, pilihan akhir tetap di pelanggan.
            String peringatan = "true".equals(req.getParameter("lanjut")) ? null
                : peringatanUkuran(produk, ukuran, idPelanggan(req));
            if (peringatan != null) {
                peringatan(req, peringatan);
                return alihkan(halamanProduk);
            }

            sewa.simpan(idPelanggan(req));
            pesan(req, "Pesanan #" + sewa.getIdSewa() + " berhasil dibuat. Silakan lanjutkan pembayaran.");
            return alihkan("/riwayat");
        } catch (BisnisException e) {
            // Isian salah: kembali ke halaman produk supaya pelanggan bisa langsung memperbaikinya.
            galat(req, e.getMessage());
            return alihkan(halamanProduk);
        }
    }

    @PostMapping("/sewa/batal")
    public String batal(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");

        Penyewaan sewa = Penyewaan.ambil(id(req));
        // Pelanggan hanya boleh membatalkan pesanannya sendiri.
        if (sewa == null || sewa.getIdPelanggan() != idPelanggan(req)) {
            throw new BisnisException("Pesanan tidak ditemukan.");
        }
        if (sewa.batalkan()) {
            pesan(req, "Pesanan #" + sewa.getIdSewa() + " dibatalkan.");
        } else {
            galat(req, "Pesanan dengan status \"" + sewa.tampilkanStatus() + "\" tidak dapat dibatalkan.");
        }
        return alihkan("/riwayat");
    }

    // ---------- Pembantu ----------

    /** Mengubah daftar Penyewaan menjadi Map yang dibaca riwayat.jsp dan admin/dashboard.jsp. */
    static List<Map<String, Object>> untukTampilan(List<Penyewaan> daftar) {
        List<Map<String, Object>> hasil = new ArrayList<>();
        for (Penyewaan sewa : daftar) {
            List<Map<String, Object>> items = new ArrayList<>();
            for (ItemSewa item : sewa.getDaftarItem()) {
                items.add(Map.of("nama", item.getProduk().getNama(), "ukuran", item.getUkuran(),
                    "jumlah", item.getJumlah()));
            }

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", sewa.getIdSewa());
            m.put("pelanggan", sewa.getNamaPelanggan());
            m.put("status", sewa.getStatus());
            m.put("statusLabel", sewa.tampilkanStatus());
            m.put("mulai", sewa.getTglMulai());
            m.put("selesai", sewa.getTglSelesai());
            m.put("durasi", sewa.hitungDurasi());
            m.put("total", sewa.hitungTotal());
            m.put("items", items);
            m.put("dapatDibatalkan", sewa.isDapatDibatalkan());
            m.put("transaksi", PembayaranController.untukTampilan(Transaksi.untukSewa(sewa.getIdSewa())));   // Tiara, FR-12
            if (StatusSewa.DIKEMBALIKAN.equals(sewa.getStatus())) {
                m.put("pengembalian", DataPengembalian.ambil(sewa));
            }
            hasil.add(m);
        }
        return hasil;
    }

    /** Teks peringatan bila ukuran tidak cocok; null bila cocok, all size, atau ukuran badan belum diisi. */
    private static String peringatanUkuran(Produk produk, String ukuran, int idPelanggan) {
        PanduanUkuran panduan = produk.getPanduanUkuran();
        UkuranPelanggan badan = panduan == null ? null : UkuranPelanggan.ambil(idPelanggan);
        if (badan == null || panduan.cocok(badan, ukuran)) {
            return null;
        }
        return "Ukuran " + ukuran + " " + panduan.bandingkanUkuran(badan, ukuran) + " untuk Anda. Ukuran yang disarankan: "
            + panduan.tentukanUkuran(badan) + ". Isi kembali form bila tetap ingin memesan.";
    }

    private static int idPelanggan(HttpServletRequest req) {
        return (Integer) req.getSession().getAttribute("idPengguna");
    }

    private static int bacaAngka(HttpServletRequest req, String nama) {
        try {
            return Integer.parseInt(req.getParameter(nama));
        } catch (NumberFormatException e) {
            throw new BisnisException("Isian " + nama + " harus berupa angka.");
        }
    }

    /** Membaca tanggal dari input type="date" (format yyyy-MM-dd). Dipakai juga oleh AdminController. */
    static LocalDate bacaTanggal(HttpServletRequest req, String nama) {
        String teks = req.getParameter(nama);
        if (teks == null || teks.isBlank()) {
            throw new BisnisException("Tanggal wajib diisi.");
        }
        try {
            return LocalDate.parse(teks);
        } catch (DateTimeParseException e) {
            throw new BisnisException("Format tanggal tidak valid.");
        }
    }
}
