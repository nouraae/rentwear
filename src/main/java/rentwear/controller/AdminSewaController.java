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
 * PJ: - (FR-14)
 * Halaman: admin/dashboard.jsp (daftar pesanan + serahkan / catat pengembalian).
 * TODO: serahkan -> Penyewaan.ubahStatus(SEDANG_DISEWA); kembali -> Admin.catatPengembalian(DataPengembalian)
 *       (hitung denda telat dan biaya kerusakan, lepaskan jadwal, status DIKEMBALIKAN).
 */
@Controller
public class AdminSewaController {

    @GetMapping({"/admin", "/admin/sewa"})
    public String dasbor(HttpSession session, Model model) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        model.addAttribute("daftar", DataTiruan.riwayat());
        return "admin/dashboard";
    }

    @PostMapping("/admin/sewa/{id}/serahkan")
    public String serahkan(@PathVariable long id, HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/admin";
    }

    @PostMapping("/admin/sewa/{id}/kembali")
    public String kembali(@PathVariable long id, @RequestParam String tglKembali, @RequestParam String kondisi,
                          HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/admin";
    }
}
