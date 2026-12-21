package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import rentwear.dev.DataTiruan;

/**
 * PJ: (FR-13)
 * Halaman: admin/transaksi.jsp
 *   GET  /admin/transaksi              daftar transaksi
 *   POST /admin/transaksi/verifikasi   parameter id, setuju (true / false)
 * TODO: Admin.verifikasiTransaksi(t, setuju) -> Transaksi.verifikasi(); bila LUNAS ubah Penyewaan ke DIPESAN.
 */
@WebServlet({ "/admin/transaksi", "/admin/transaksi/verifikasi" })
public class AdminTransaksiServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        req.setAttribute("daftar", DataTiruan.transaksi());
        tampil(req, resp, "admin/transaksi");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        belumJadi(req);
        alihkan(req, resp, "/admin/transaksi");
    }
}
