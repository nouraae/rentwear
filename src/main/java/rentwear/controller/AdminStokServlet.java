package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

import rentwear.dev.DataTiruan;

/**
 * PJ: (FR-07)
 * Halaman: admin/kalender.jsp (stok per ukuran + kalender pemakaian).
 *   GET  /admin/kalender?id=1       halaman stok dan jadwal produk
 *   POST /admin/kalender/stok       ubah stok (parameter id, ukuran, aksi = tambah | kurangi | rusak, jumlah)
 * TODO: Admin.perbaruiStok / tandaiRusak -> StokProduk.tambahStok/kurangiStok/tandaiRusak (jaga tidak negatif);
 *       Admin.lihatKalender(produk) -> daftar JadwalSewa.
 */
@WebServlet({ "/admin/kalender", "/admin/kalender/stok" })
public class AdminStokServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        req.setAttribute("p", DataTiruan.produk(id(req)));
        req.setAttribute("jadwal", List.of(Map.of("ukuran", "M", "jumlah", 1, "mulai", "2026-12-20", "selesai", "2026-12-24")));
        tampil(req, resp, "admin/kalender");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        belumJadi(req);
        alihkan(req, resp, "/admin/kalender?id=" + req.getParameter("id"));
    }
}
