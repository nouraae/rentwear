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
 * PJ: - (FR-13)
 * Halaman: admin/transaksi.jsp
 * TODO: Admin.verifikasiTransaksi(t, setuju) -> Transaksi.verifikasi(); bila LUNAS ubah Penyewaan ke DIPESAN.
 */
@Controller
public class AdminTransaksiController {

    @GetMapping("/admin/transaksi")
    public String daftar(HttpSession session, Model model) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        model.addAttribute("daftar", DataTiruan.transaksi());
        return "admin/transaksi";
    }

    @PostMapping("/admin/transaksi/{id}/verifikasi")
    public String verifikasi(@PathVariable long id, @RequestParam boolean setuju, HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/admin/transaksi";
    }
}
