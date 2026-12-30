package rentwear.controller;

import java.util.List;
import java.util.Map;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.config.Tampilan;
import rentwear.dev.DataTiruan;
import rentwear.exception.BisnisException;
import rentwear.model.DataPengembalian;
import rentwear.model.Penyewaan;
import rentwear.model.StatusSewa;
import rentwear.model.Transaksi;
import rentwear.model.TransferBank;

/**
 * Semua halaman Admin dalam satu controller (semua rute diawali /admin, hanya untuk peran Admin).
 * Dikelompokkan per paket; tiap bagian punya PJ sendiri.
 */
@Controller
@RequestMapping("/admin")
public class AdminController extends BaseController {

    // ======================= Paket 5 Penyewaan (FR-14) =======================
    // PJ: Neila. Halaman: admin/dashboard.jsp (daftar pesanan + serahkan / catat pengembalian).
    //   GET  /admin                  daftar pesanan
    //   POST /admin/sewa/serahkan    parameter id
    //   POST /admin/sewa/kembali     parameter id, tglKembali, kondisi

    @GetMapping("")
    public String dashboard(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("daftar", SewaController.untukTampilan(Penyewaan.semua()));
        return tampil(req, "admin/dashboard");
    }

    @PostMapping("/sewa/serahkan")
    public String serahkanSewa(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        Penyewaan sewa = ambilSewa(req);
        if (sewa.ubahStatus(StatusSewa.SEDANG_DISEWA)) {
            pesan(req, "Pakaian untuk pesanan #" + sewa.getIdSewa() + " sudah diserahkan.");
        } else {
            galat(req, "Pesanan dengan status \"" + sewa.tampilkanStatus() + "\" belum bisa diserahkan.");
        }
        return alihkan("/admin");
    }

    @PostMapping("/sewa/kembali")
    public String catatKembali(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        Penyewaan sewa = ambilSewa(req);
        try {
            DataPengembalian data = new DataPengembalian(sewa);
            data.prosesPengembalian(SewaController.bacaTanggal(req, "tglKembali"), req.getParameter("kondisi"));
            data.simpan();
            pesan(req, "Pengembalian pesanan #" + sewa.getIdSewa() + " tercatat. Denda telat Rp"
                + Tampilan.rupiah(data.hitungDendaTelat()) + ", biaya kerusakan Rp"
                + Tampilan.rupiah(data.hitungBiayaKerusakan()) + ", total tagihan Rp"
                + Tampilan.rupiah(data.hitungTotalBiaya()) + ".");
        } catch (BisnisException e) {
            galat(req, e.getMessage());
        }
        return alihkan("/admin");
    }

    private static Penyewaan ambilSewa(HttpServletRequest req) {
        Penyewaan sewa = Penyewaan.ambil(id(req));
        if (sewa == null) {
            throw new BisnisException("Pesanan tidak ditemukan.");
        }
        return sewa;
    }

    // ======================= Paket 2 Produk (FR-03) =======================
    // Halaman: admin/produk.jsp (tabel + form tambah/ubah).
    //   GET  /admin/produk        daftar produk
    //   POST /admin/produk        simpan (id kosong = tambah, id terisi = ubah)
    //   POST /admin/produk/hapus  hapus (parameter id)
    // TODO: Admin.tambahProduk / ubahProduk / hapusProduk -> Katalog. Pilih subkelas (Gaun/Jas/PakaianAdat/Aksesoris)
    //       berdasarkan parameter jenis, isi atribut khusus tiap jenis.
    //       Parameter simpan: id, jenis (GAUN/JAS/ADAT/AKSESORIS), nama, kategori, warna, hargaDasar, bahan, atribut,
    //       biayaPembersihan (jas), stokS, stokM, stokL, stokXL, stokAll (jumlah stok awal per ukuran).

    @GetMapping("/produk")
    public String daftarProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("produk", DataTiruan.produk());
        return tampil(req, "admin/produk");
    }

    @PostMapping({ "/produk", "/produk/hapus" })
    public String simpanProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        belumJadi(req);
        return alihkan("/admin/produk");
    }

    // ======================= Paket 3 Ketersediaan (FR-07) =======================
    // Halaman: admin/kalender.jsp (stok per ukuran + kalender pemakaian).
    //   GET  /admin/kalender?id=1       halaman stok dan jadwal produk
    //   POST /admin/kalender/stok       ubah stok (parameter id, ukuran, aksi = tambah | kurangi | rusak, jumlah)
    // TODO: Admin.perbaruiStok / tandaiRusak -> StokProduk.tambahStok/kurangiStok/tandaiRusak (jaga tidak negatif);
    //       Admin.lihatKalender(produk) -> daftar JadwalSewa.

    @GetMapping("/kalender")
    public String kalender(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("p", DataTiruan.produk(id(req)));
        req.setAttribute("jadwal", List.of(Map.of("ukuran", "M", "jumlah", 1, "mulai", "2026-12-20", "selesai", "2026-12-24")));
        return tampil(req, "admin/kalender");
    }

    @PostMapping("/kalender/stok")
    public String ubahStok(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        belumJadi(req);
        return alihkan("/admin/kalender?id=" + req.getParameter("id"));
    }

    // ======================= Paket 6 Pembayaran (FR-13) =======================
    // PJ: Tiara. Halaman: admin/transaksi.jsp
    //   GET  /admin/transaksi              daftar transaksi
    //   GET  /admin/transaksi/bukti        berkas bukti transfer (parameter id)
    //   POST /admin/transaksi/verifikasi   parameter id, setuju (true / false)

    @GetMapping("/transaksi")
    public String daftarTransaksi(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("daftar", Transaksi.semua().stream().map(PembayaranController::untukTampilan).toList());
        return tampil(req, "admin/transaksi");
    }

    @GetMapping("/transaksi/bukti")
    public ResponseEntity<Resource> buktiTransfer(HttpServletRequest req) {
        if (!cek(req, "Admin")) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        if (!(ambilTransaksi(req).getPembayaran() instanceof TransferBank transfer) || transfer.getBuktiTransfer() == null) {
            throw new BisnisException("Transaksi ini tidak memiliki bukti transfer.");
        }
        Resource berkas = new FileSystemResource(PembayaranController.FOLDER_BUKTI.resolve(transfer.getBuktiTransfer()));
        if (!berkas.exists()) {
            throw new BisnisException("Berkas bukti transfer tidak ditemukan di komputer ini.");
        }
        return ResponseEntity.ok()
            .contentType(MediaTypeFactory.getMediaType(berkas).orElse(MediaType.APPLICATION_OCTET_STREAM))
            .header("X-Content-Type-Options", "nosniff")
            .body(berkas);
    }

    @PostMapping("/transaksi/verifikasi")
    public String verifikasiTransaksi(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        String setuju = req.getParameter("setuju");
        if (!"true".equals(setuju) && !"false".equals(setuju)) {
            throw new BisnisException("Pilih setujui atau tolak.");
        }
        Transaksi t = ambilTransaksi(req);
        try {
            t.verifikasi("true".equals(setuju));
            pesan(req, "Transaksi #" + t.getIdTransaksi() + (t.isLunas()
                ? " disetujui. Pesanan #" + t.getIdSewa() + " sekarang berstatus Dipesan."
                : " ditolak. Pelanggan dapat mengirim ulang pembayaran."));
        } catch (BisnisException e) {
            galat(req, e.getMessage());
        }
        return alihkan("/admin/transaksi");
    }

    private static Transaksi ambilTransaksi(HttpServletRequest req) {
        Transaksi t = Transaksi.ambil(id(req));
        if (t == null) {
            throw new BisnisException("Transaksi tidak ditemukan.");
        }
        return t;
    }
}
