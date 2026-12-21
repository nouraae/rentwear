package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * PJ: (FR-12)
 * Halaman: form bayar ada di riwayat.jsp; struk di struk.jsp.
 *   POST /sewa/bayar          form multipart; parameter id (id sewa), metode (DOMPET / TRANSFER),
 *                              DOMPET: penyedia, noTelepon;  TRANSFER: namaBank, noRekening, buktiTransfer (file, req.getPart("buktiTransfer"))
 *   GET  /transaksi/struk     parameter id (id transaksi)
 * TODO: Pelanggan.checkout(sewa, pembayaran) -> Transaksi.prosesPembayaran(); DompetDigital / TransferBank
 *       dipilih berdasarkan parameter metode (polimorfisme bayar()).
 */
@MultipartConfig(maxFileSize = 2 * 1024 * 1024)   // maksimal 2 MB per berkas bukti
@WebServlet({ "/sewa/bayar", "/transaksi/struk" })
public class PembayaranServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Pelanggan") && !cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        // TODO: ganti dengan Transaksi.buatStruk().
        req.setAttribute("struk", "STRUK TRANSAKSI #" + id(req) + "\n(isi dari Transaksi.buatStruk())");
        tampil(req, resp, "struk");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Pelanggan")) { alihkan(req, resp, "/login"); return; }
        // TODO: buat objek Pembayaran sesuai metode, lalu checkout.
        belumJadi(req);
        alihkan(req, resp, "/riwayat");
    }
}
