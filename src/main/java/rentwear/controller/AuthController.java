package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

/**
 * PJ: - (FR-01, FR-02)
 * Halaman: login.jsp, daftar.jsp, profil.jsp (halaman ukuran ada di UkuranController, Paket 4)
 * TODO: panggil AuthService (registrasi, login, ubahProfil).
 * TODO: setelah login sukses simpan session.setAttribute("peran", pengguna.getPeran()) dan "nama".
 */
@Controller
public class AuthController {

    @GetMapping("/login")
    public String formLogin() { return "login"; }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String kataSandi, HttpSession session, RedirectAttributes ra) {
        // TODO: cocokkan kredensial lewat Pengguna.masuk(); isi session; arahkan sesuai peran.
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/login";
    }

    @GetMapping("/daftar")
    public String formDaftar() { return "daftar"; }

    @PostMapping("/daftar")
    public String daftar(@RequestParam String nama, @RequestParam String email, @RequestParam String noTelepon,
                         @RequestParam String kataSandi, RedirectAttributes ra) {
        // TODO: Pelanggan.registrasi(): email harus unik, kata sandi minimal 6 karakter, simpan dalam bentuk hash.
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/daftar";
    }

    @GetMapping("/keluar")
    public String keluar(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/profil")
    public String profil(HttpSession session) {
        if (!Akses.cek(session, "Pelanggan") && !Akses.cek(session, "Admin")) return "redirect:/login";
        return "profil";
    }

    @PostMapping("/profil")
    public String ubahProfil(@RequestParam String nama, @RequestParam String noTelepon, RedirectAttributes ra) {
        // TODO: Pengguna.ubahProfil(nama, noTelepon)
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/profil";
    }
}
