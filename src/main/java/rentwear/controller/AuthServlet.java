package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * PJ: (FR-01, FR-02)
 * Halaman: login.jsp, daftar.jsp, profil.jsp (halaman ukuran ada di UkuranServlet, Paket 4)
 * TODO: pakai Pengguna / Pelanggan (registrasi, masuk, ubahProfil) yang memakai JDBC (Koneksi.buka()).
 * TODO: setelah login sukses: session "idPengguna" (int), "nama", dan "peran".
 */
@WebServlet({ "/login", "/daftar", "/keluar", "/profil" })
public class AuthServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/login":
                tampil(req, resp, "login");
                break;
            case "/daftar":
                tampil(req, resp, "daftar");
                break;
            case "/keluar":
                req.getSession().invalidate();
                alihkan(req, resp, "/");
                break;
            default: // /profil
                if (!cek(req, "Pelanggan") && !cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
                tampil(req, resp, "profil");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/login":
                // TODO: String email = req.getParameter("email"); String kataSandi = req.getParameter("kataSandi");
                //       cocokkan lewat Pengguna.masuk(); isi session; arahkan sesuai peran.
                belumJadi(req);
                alihkan(req, resp, "/login");
                break;
            case "/daftar":
                // TODO: parameter nama, email, noTelepon, kataSandi.
                //       Pelanggan.registrasi(): email harus unik, kata sandi minimal 6 karakter, simpan dalam bentuk hash.
                belumJadi(req);
                alihkan(req, resp, "/daftar");
                break;
            default: // /profil
                // TODO: parameter nama, noTelepon -> Pengguna.ubahProfil(nama, noTelepon)
                belumJadi(req);
                alihkan(req, resp, "/profil");
        }
    }
}
