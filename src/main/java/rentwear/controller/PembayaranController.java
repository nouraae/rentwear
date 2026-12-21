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
 * PJ: - (FR-12)
 * Halaman: form bayar ada di riwayat.jsp; struk di struk.jsp.
 * TODO: Pelanggan.checkout(sewa, pembayaran) -> Transaksi.prosesPembayaran(); DompetDigital / TransferBank
 *       dipilih berdasarkan parameter metode (polimorfisme bayar()).
 */
@Controller
public class PembayaranController {

    @PostMapping("/sewa/{id}/bayar")
    public String bayar(@PathVariable long id, @RequestParam String metode,
                        @RequestParam(required = false) String penyedia, @RequestParam(required = false) String noTelepon,
                        @RequestParam(required = false) String namaBank, @RequestParam(required = false) String noRekening,
                        @RequestParam(required = false) String buktiTransfer, HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Pelanggan")) return "redirect:/login";
        // TODO: buat objek Pembayaran sesuai metode, lalu checkout.
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/riwayat";
    }

    @GetMapping("/transaksi/{id}/struk")
    public String struk(@PathVariable long id, HttpSession session, Model model) {
        if (!Akses.cek(session, "Pelanggan") && !Akses.cek(session, "Admin")) return "redirect:/login";
        // TODO: ganti dengan Transaksi.buatStruk().
        model.addAttribute("struk", "STRUK TRANSAKSI #" + id + "\n(isi dari Transaksi.buatStruk())");
        return "struk";
    }
}
