package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;

/**
 * PJ: (FR-01, FR-02)
 * Halaman: login.jsp, daftar.jsp, profil.jsp (halaman ukuran ada di UkuranController, Paket 4)
 * TODO: pakai Pengguna / Pelanggan (registrasi, masuk, ubahProfil) yang memakai JDBC (Koneksi.buka()).
 * TODO: setelah login sukses: session "idPengguna" (int), "nama", dan "peran".
 */
@Controller
public class AuthController extends BaseController {

    @GetMapping("/login")
    public String formLogin(HttpServletRequest req) {
        return tampil(req, "login");
    }

    @GetMapping("/daftar")
    public String formDaftar(HttpServletRequest req) {
        return tampil(req, "daftar");
    }

    @GetMapping("/keluar")
    public String keluar(HttpServletRequest req) {
        req.getSession().invalidate();
        return alihkan("/");
    }

    @GetMapping("/profil")
    public String profil(HttpServletRequest req) {
        if (!cek(req, "Pelanggan") && !cek(req, "Admin")) return alihkan("/login");
        return tampil(req, "profil");
    }

    @PostMapping("/login")
    public String login(HttpServletRequest req) {
        // TODO: String email = req.getParameter("email"); String kataSandi = req.getParameter("kataSandi");
        //       cocokkan lewat Pengguna.masuk(); isi session; arahkan sesuai peran.
        belumJadi(req);
        return alihkan("/login");
    }

    @PostMapping("/daftar")
    public String daftar(HttpServletRequest req) {
        // TODO: parameter nama, email, noTelepon, kataSandi.
        //       Pelanggan.registrasi(): email harus unik, kata sandi minimal 6 karakter, simpan dalam bentuk hash.
        belumJadi(req);
        return alihkan("/daftar");
    }

    @PostMapping("/profil")
    public String ubahProfil(HttpServletRequest req) {
        // TODO: parameter nama, noTelepon -> Pengguna.ubahProfil(nama, noTelepon)
        belumJadi(req);
        return alihkan("/profil");
    }
}
