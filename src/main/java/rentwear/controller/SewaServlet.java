package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import rentwear.dev.DataTiruan;

/**
 * PJ: (FR-10, FR-11)
 * Halaman: riwayat.jsp (daftar sewa + stepper status). Form pesan ada di produk-detail.jsp.
 *   POST /sewa         pesan (parameter produkId, ukuran, jumlah, mulai, selesai, lanjut)
 *   GET  /riwayat      riwayat sewa pelanggan
 *   POST /sewa/batal   batalkan (parameter id)
 * TODO: Penyewaan.tambahItem() memanggil ManajerKetersediaan.cekKetersediaan();
 *       riwayat -> Pelanggan.lihatRiwayatSewa(); batal -> Penyewaan.batalkan().
 */
@WebServlet({ "/sewa", "/riwayat", "/sewa/batal" })
public class SewaServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Pelanggan")) { alihkan(req, resp, "/login"); return; }
        // TODO: ganti DataTiruan.riwayat() dengan Pelanggan.lihatRiwayatSewa().
        req.setAttribute("daftar", DataTiruan.riwayat());
        tampil(req, resp, "riwayat");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Pelanggan")) { alihkan(req, resp, "/login"); return; }
        if (req.getServletPath().equals("/sewa/batal")) {
            // TODO: Pelanggan.batalkanSewa(id) -> lepaskan jadwal.
            belumJadi(req);
            alihkan(req, resp, "/riwayat");
            return;
        }
        // TODO: buat Penyewaan, tambahItem, simpan, reservasi jadwal.
        // FR-09: bila ukuran tidak cocok (PanduanUkuran.bandingkanUkuran()) dan parameter "lanjut" kosong,
        //        peringatan(req, "...") lalu kembali ke detail; bila lanjut == "true" tetap diproses (pilihan akhir di pelanggan).
        belumJadi(req);
        alihkan(req, resp, "/produk?id=" + req.getParameter("produkId"));
    }
}
