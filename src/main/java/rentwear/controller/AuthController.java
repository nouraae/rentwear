package rentwear.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import rentwear.config.Koneksi;
import rentwear.model.Admin;
import rentwear.model.Pelanggan;
import rentwear.model.Pengguna;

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
        HttpSession session = req.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return alihkan("/");
    }

    @GetMapping("/profil")
    public String profil(HttpServletRequest req) {

        if (!cek(req, "Pelanggan") && !cek(req, "Admin")) {
            return alihkan("/login");
        }

        int idPengguna = (Integer)
            req.getSession().getAttribute("idPengguna");

        String sql = """
            SELECT nama, email, no_telepon
            FROM pengguna
            WHERE id_pengguna = ?
            """;

        try (Connection conn = Koneksi.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPengguna);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    req.setAttribute("email", rs.getString("email"));
                    req.setAttribute("noTelepon",
                        rs.getString("no_telepon"));
                }
            }

        } catch (SQLException e) {
            galat(req, "Gagal mengambil data profil.");
        }

        return tampil(req, "profil");
    }

    @PostMapping("/login")
    public String login(HttpServletRequest req) {

        String email = req.getParameter("email");
        String kataSandi = req.getParameter("kataSandi");

        if (email == null || email.isBlank()
                || kataSandi == null || kataSandi.isBlank()) {
            galat(req, "Email dan kata sandi wajib diisi.");
            return alihkan("/login");
        }

        Pengguna pengguna = new Pelanggan();
        boolean berhasil = pengguna.masuk(email.trim(), kataSandi);

        if (!berhasil) {
            pengguna = new Admin();
            berhasil = pengguna.masuk(email.trim(), kataSandi);
        }

        if (!berhasil) {
            galat(req, "Email atau kata sandi tidak sesuai.");
            return alihkan("/login");
        }

        HttpSession session = req.getSession(true);
        session.setAttribute("idPengguna", pengguna.getIdPengguna());
        session.setAttribute("nama", pengguna.getNama());
        session.setAttribute("peran", pengguna.getPeran());

        pesan(req, "Selamat datang, " + pengguna.getNama() + "!");

        if ("Admin".equals(pengguna.getPeran())) {
            return alihkan("/admin");
        }

        return alihkan("/");
    }

    @PostMapping("/daftar")
    public String daftar(HttpServletRequest req) {

        String nama = req.getParameter("nama");
        String email = req.getParameter("email");
        String noTelepon = req.getParameter("noTelepon");
        String kataSandi = req.getParameter("kataSandi");

        try {
            Pelanggan pelanggan = new Pelanggan();

            boolean berhasil = pelanggan.registrasi(
                nama, email, kataSandi, noTelepon
            );

            if (!berhasil) {
                galat(req, "Email sudah terdaftar. Gunakan email lain.");
                return alihkan("/daftar");
            }

            pesan(req, "Registrasi berhasil. Silakan masuk.");
            return alihkan("/login");

        } catch (IllegalArgumentException e) {
            galat(req, e.getMessage());
            return alihkan("/daftar");

        } catch (IllegalStateException e) {
            galat(req, "Registrasi gagal. Silakan coba kembali.");
            return alihkan("/daftar");
        }
    }

    @PostMapping("/profil")
    public String ubahProfil(HttpServletRequest req) {

        if (!cek(req, "Pelanggan") && !cek(req, "Admin")) {
            return alihkan("/login");
        }

        String nama = req.getParameter("nama");
        String noTelepon = req.getParameter("noTelepon");

        int idPengguna = (Integer)
            req.getSession().getAttribute("idPengguna");

        Pengguna pengguna;

        if (cek(req, "Admin")) {
            pengguna = new Admin();
        } else {
            pengguna = new Pelanggan();
        }

        pengguna.setIdPengguna(idPengguna);

        try {
            pengguna.ubahProfil(nama, noTelepon);

            req.getSession().setAttribute("nama", nama.trim());
            pesan(req, "Profil berhasil diperbarui.");

        } catch (IllegalArgumentException e) {
            galat(req, e.getMessage());

        } catch (IllegalStateException e) {
            galat(req, "Gagal memperbarui profil.");
        }

        return alihkan("/profil");
    }
}