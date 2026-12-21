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
 * PJ: - (FR-07)
 * Halaman: admin/kalender.jsp (stok per ukuran + kalender pemakaian).
 * TODO: Admin.perbaruiStok / tandaiRusak -> StokProduk.tambahStok/kurangiStok/tandaiRusak (jaga tidak negatif);
 *       Admin.lihatKalender(produk) -> daftar JadwalSewa.
 */
@Controller
public class AdminStokController {

    @GetMapping("/admin/kalender/{idProduk}")
    public String kalender(@PathVariable long idProduk, HttpSession session, Model model) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        model.addAttribute("p", DataTiruan.produk(idProduk));
        model.addAttribute("jadwal", List.of(Map.of("ukuran", "M", "jumlah", 1, "mulai", "2026-12-20", "selesai", "2026-12-24")));
        return "admin/kalender";
    }

    @PostMapping("/admin/kalender/{idProduk}/stok")
    public String ubahStok(@PathVariable long idProduk, @RequestParam String ukuran, @RequestParam String aksi,
                           @RequestParam int jumlah, HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        // aksi: tambah | kurangi | rusak
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/admin/kalender/" + idProduk;
    }
}
