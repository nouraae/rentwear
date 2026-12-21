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
 * PJ: - (FR-03)
 * Halaman: admin/produk.jsp (tabel + form tambah/ubah).
 * TODO: Admin.tambahProduk / ubahProduk / hapusProduk -> Katalog. Pilih subkelas (Gaun/Jas/PakaianAdat/Aksesoris)
 *       berdasarkan parameter jenis, isi atribut khusus tiap jenis.
 */
@Controller
public class AdminProdukController {

    @GetMapping("/admin/produk")
    public String daftar(HttpSession session, Model model) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        model.addAttribute("produk", DataTiruan.produk());
        return "admin/produk";
    }

    @PostMapping("/admin/produk")
    public String simpan(@RequestParam(required = false) Long id, @RequestParam String jenis, @RequestParam String nama,
                         @RequestParam String kategori, @RequestParam String warna, @RequestParam double hargaDasar,
                         @RequestParam(required = false) String atribut, HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/admin/produk";
    }

    @PostMapping("/admin/produk/{id}/hapus")
    public String hapus(@PathVariable long id, HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Admin")) return "redirect:/login";
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/admin/produk";
    }
}
