package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * PJ: (FR-08, FR-09)
 * Halaman: ukuran.jsp (form ukuran badan pelanggan).
 * TODO: UkuranPelanggan.perbarui(...) lewat Pelanggan; tampilkan ukuran yang sudah tersimpan di form.
 */
@WebServlet("/ukuran")
public class UkuranServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Pelanggan")) { alihkan(req, resp, "/login"); return; }
        tampil(req, resp, "ukuran");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Pelanggan")) { alihkan(req, resp, "/login"); return; }
        // TODO: parameter tinggi, dada, pinggang, pinggul -> UkuranPelanggan.perbarui(...) (memanggil validasi() private).
        belumJadi(req);
        alihkan(req, resp, "/ukuran");
    }
}
