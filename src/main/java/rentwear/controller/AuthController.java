package rentwear.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import rentwear.dev.DataTiruan;

/**
 * PJ: - (FR-01, FR-02, FR-08)
 * Halaman: login.jsp, daftar.jsp, profil.jsp, ukuran.jsp
 * TODO: panggil AuthService (registrasi, login, ubahProfil) dan UkuranPelanggan.perbarui().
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

    @GetMapping("/ukuran")
    public String ukuran(HttpSession session) {
        if (!Akses.cek(session, "Pelanggan")) return "redirect:/login";
        return "ukuran";
    }

    @PostMapping("/ukuran")
    public String simpanUkuran(@RequestParam double tinggi, @RequestParam double dada, @RequestParam double pinggang,
                               @RequestParam double pinggul, RedirectAttributes ra) {
        // TODO: UkuranPelanggan.perbarui(...) (memanggil validasi() private).
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/ukuran";
    }
}
