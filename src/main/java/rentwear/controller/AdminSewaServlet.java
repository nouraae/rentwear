package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import rentwear.dev.DataTiruan;

/**
 * PJ: (FR-14)
 * Halaman: admin/dashboard.jsp (daftar pesanan + serahkan / catat pengembalian).
 *   GET  /admin                  daftar pesanan
 *   POST /admin/sewa/serahkan    parameter id
 *   POST /admin/sewa/kembali     parameter id, tglKembali, kondisi
 * TODO: serahkan -> Penyewaan.ubahStatus(SEDANG_DISEWA); kembali -> Admin.catatPengembalian(DataPengembalian)
 *       (hitung denda telat dan biaya kerusakan, lepaskan jadwal, status DIKEMBALIKAN).
 */
@WebServlet({ "/admin", "/admin/sewa/serahkan", "/admin/sewa/kembali" })
public class AdminSewaServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        req.setAttribute("daftar", DataTiruan.riwayat());
        tampil(req, resp, "admin/dashboard");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        belumJadi(req);
        alihkan(req, resp, "/admin");
    }
}
