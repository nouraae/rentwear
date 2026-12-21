package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

/**
 * PJ: - (FR-08, FR-09)
 * Halaman: ukuran.jsp (form ukuran badan pelanggan).
 * TODO: UkuranPelanggan.perbarui(...) lewat Pelanggan; tampilkan ukuran yang sudah tersimpan di form.
 */
@Controller
public class UkuranController {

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
