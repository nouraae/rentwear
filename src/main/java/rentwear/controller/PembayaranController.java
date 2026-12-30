package rentwear.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.exception.BisnisException;
import rentwear.model.DompetDigital;
import rentwear.model.Pembayaran;
import rentwear.model.Penyewaan;
import rentwear.model.Transaksi;
import rentwear.model.TransferBank;

/**
 * PJ: Tiara (FR-12)
 * Halaman: form bayar ada di riwayat.jsp; struk di struk.jsp.
 *   POST /sewa/bayar          form multipart; parameter id (id sewa), metode (DOMPET / TRANSFER),
 *                              DOMPET: penyedia, noTelepon;  TRANSFER: namaBank, noRekening, buktiTransfer (file)
 *   GET  /transaksi/struk     parameter id (id transaksi)
 * Bukti transfer disimpan di folder FOLDER_BUKTI (di luar proyek, agar tidak ikut ter-commit);
 * tabel transaksi hanya menyimpan nama berkasnya. Ukuran maksimal 2 MB (application.properties).
 */
@Controller
public class PembayaranController extends BaseController {
    static final Path FOLDER_BUKTI = Path.of(System.getProperty("user.home"), "rentwear-bukti");
    private static final List<String> EKSTENSI_BUKTI = List.of("jpg", "jpeg", "png", "webp", "pdf");

    @GetMapping("/transaksi/struk")
    public String struk(HttpServletRequest req) {
        if (!cek(req, "Pelanggan") && !cek(req, "Admin")) return alihkan("/login");

        Transaksi t = Transaksi.ambil(id(req));
        // Pelanggan hanya boleh melihat struknya sendiri; admin boleh melihat semua.
        if (t == null || (!cek(req, "Admin") && t.getIdPelanggan() != idPelanggan(req))) {
            throw new BisnisException("Transaksi tidak ditemukan.");
        }
        req.setAttribute("struk", t.buatStruk());
        return tampil(req, "struk");
    }

    @PostMapping("/sewa/bayar")
    public String bayar(HttpServletRequest req,
            @RequestParam(name = "buktiTransfer", required = false) MultipartFile bukti) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");

        Penyewaan sewa = Penyewaan.ambil(id(req));
        if (sewa == null || sewa.getIdPelanggan() != idPelanggan(req)) {
            throw new BisnisException("Pesanan tidak ditemukan.");
        }

        try {
            Pembayaran pembayaran = buatPembayaran(req, sewa, bukti);
            Transaksi transaksi = new Transaksi(sewa, pembayaran);   // memeriksa pesanan masih menunggu pembayaran
            Transaksi lama = Transaksi.untukSewa(sewa.getIdSewa());
            if (lama != null) {
                lama.gantiPembayaran(pembayaran);                    // hanya boleh bila sebelumnya ditolak
                transaksi = lama;
            }

            if (!transaksi.prosesPembayaran()) {
                throw new BisnisException("Pembayaran gagal. Periksa kembali data "
                    + pembayaran.getMetodeBayar() + " yang Anda isi.");
            }
            simpanTransaksi(transaksi, bukti);
            pesan(req, "Pembayaran pesanan #" + sewa.getIdSewa() + " terkirim. Mohon tunggu verifikasi admin.");
        } catch (BisnisException e) {
            // Isian salah: kembali ke riwayat supaya pelanggan bisa langsung memperbaikinya.
            galat(req, e.getMessage());
        }
        return alihkan("/riwayat");
    }

    // ---------- Pembantu ----------

    /** Map yang dibaca riwayat.jsp dan admin/transaksi.jsp; null bila pesanan belum punya transaksi. */
    static Map<String, Object> untukTampilan(Transaksi t) {
        if (t == null) {
            return null;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getIdTransaksi());
        m.put("idSewa", t.getIdSewa());
        m.put("pelanggan", t.getNamaPelanggan());
        m.put("tanggal", t.getTglTransaksi());
        m.put("metode", t.getMetodeBayar());
        m.put("rincian", t.getPembayaran() == null ? "" : t.getPembayaran().getRincian());
        m.put("adaBukti", t.getPembayaran() instanceof TransferBank);
        m.put("total", t.getTotalBayar());
        m.put("status", t.getStatus());
        m.put("statusLabel", t.tampilkanStatus());
        return m;
    }

    /** Memilih subkelas Pembayaran sesuai parameter metode. Setelah ini cukup memakai bayar(). */
    private static Pembayaran buatPembayaran(HttpServletRequest req, Penyewaan sewa, MultipartFile bukti) {
        String metode = req.getParameter("metode");
        double nominal = sewa.hitungTotal();   // dihitung di server, bukan dari form

        if (DompetDigital.KODE.equals(metode)) {
            return new DompetDigital(nominal, req.getParameter("penyedia"), req.getParameter("noTelepon"));
        }
        if (TransferBank.KODE.equals(metode)) {
            TransferBank transfer = new TransferBank(nominal, req.getParameter("namaBank"), req.getParameter("noRekening"));
            transfer.unggahBukti(namaBerkas(sewa, bukti));
            return transfer;
        }
        throw new BisnisException("Metode pembayaran tidak dikenal.");
    }

    /** Nama berkas baru yang acak; nama asli dari pengguna tidak dipakai sebagai path. */
    private static String namaBerkas(Penyewaan sewa, MultipartFile bukti) {
        if (bukti == null || bukti.isEmpty()) {
            throw new BisnisException("Bukti transfer wajib diunggah.");
        }
        String asli = String.valueOf(bukti.getOriginalFilename());
        String ekstensi = asli.substring(asli.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!EKSTENSI_BUKTI.contains(ekstensi)) {
            throw new BisnisException("Bukti transfer harus berupa JPG, PNG, WEBP, atau PDF.");
        }
        return "sewa-" + sewa.getIdSewa() + "-" + UUID.randomUUID() + "." + ekstensi;
    }

    /** Menyimpan berkas bukti (bila ada) lalu transaksinya. Berkas dihapus lagi bila transaksi gagal tersimpan. */
    private static void simpanTransaksi(Transaksi transaksi, MultipartFile bukti) {
        if (!(transaksi.getPembayaran() instanceof TransferBank transfer)) {
            transaksi.simpan();
            return;
        }
        Path tujuan = FOLDER_BUKTI.resolve(transfer.getBuktiTransfer());
        try {
            Files.createDirectories(FOLDER_BUKTI);
            try (InputStream isi = bukti.getInputStream()) {
                Files.copy(isi, tujuan);
            }
            try {
                transaksi.simpan();
            } catch (RuntimeException e) {
                Files.deleteIfExists(tujuan);
                throw e;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyimpan bukti transfer.", e);
        }
    }

    private static int idPelanggan(HttpServletRequest req) {
        return (Integer) req.getSession().getAttribute("idPengguna");
    }
}
