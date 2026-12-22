package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;

/**
 * PJ: (FR-12)
 * Halaman: form bayar ada di riwayat.jsp; struk di struk.jsp.
 *   POST /sewa/bayar          form multipart; parameter id (id sewa), metode (DOMPET / TRANSFER),
 *                              DOMPET: penyedia, noTelepon;  TRANSFER: namaBank, noRekening, buktiTransfer (file)
 *   GET  /transaksi/struk     parameter id (id transaksi)
 * Berkas bukti dibaca lewat req.getPart("buktiTransfer") atau parameter MultipartFile.
 * Ukuran maksimal 2 MB diatur di application.properties (spring.servlet.multipart.max-file-size).
 * TODO: Pelanggan.checkout(sewa, pembayaran) -> Transaksi.prosesPembayaran(); DompetDigital / TransferBank
 *       dipilih berdasarkan parameter metode (polimorfisme bayar()).
 */
@Controller
public class PembayaranController extends BaseController {

    @GetMapping("/transaksi/struk")
    public String struk(HttpServletRequest req) {
        if (!cek(req, "Pelanggan") && !cek(req, "Admin")) return alihkan("/login");
        // TODO: ganti dengan Transaksi.buatStruk().
        req.setAttribute("struk", "STRUK TRANSAKSI #" + id(req) + "\n(isi dari Transaksi.buatStruk())");
        return tampil(req, "struk");
    }

    @PostMapping("/sewa/bayar")
    public String bayar(HttpServletRequest req) {
        if (!cek(req, "Pelanggan")) return alihkan("/login");
        // TODO: buat objek Pembayaran sesuai metode, lalu checkout.
        belumJadi(req);
        return alihkan("/riwayat");
    }
}
