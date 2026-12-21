package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import rentwear.dev.DataTiruan;

/**
 * PJ: - (FR-10, FR-11)
 * Halaman: riwayat.jsp (daftar sewa + stepper status). Form pesan ada di produk-detail.jsp.
 * TODO: SewaService.pesanSewa(...) -> Penyewaan.tambahItem() memanggil ManajerKetersediaan.cekKetersediaan();
 *       riwayat -> Pelanggan.lihatRiwayatSewa(); batal -> Penyewaan.batalkan().
 */
@Controller
public class SewaController {

    @PostMapping("/sewa")
    public String pesan(@RequestParam long produkId, @RequestParam(required = false) String ukuran, @RequestParam int jumlah,
                        @RequestParam String mulai, @RequestParam String selesai, @RequestParam(required = false) boolean lanjut,
                        HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Pelanggan")) return "redirect:/login";
        // TODO: buat Penyewaan, tambahItem, simpan, reservasi jadwal.
        // FR-09: bila ukuran tidak cocok (PanduanUkuran.bandingkanUkuran()) dan lanjut == false, kembali ke detail dengan flash "peringatan";
        //        bila lanjut == true tetap diproses (pilihan akhir di pelanggan).
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/produk/" + produkId;
    }

    @GetMapping("/riwayat")
    public String riwayat(HttpSession session, Model model) {
        if (!Akses.cek(session, "Pelanggan")) return "redirect:/login";
        // TODO: ganti DataTiruan.riwayat() dengan Pelanggan.lihatRiwayatSewa().
        model.addAttribute("daftar", DataTiruan.riwayat());
        return "riwayat";
    }

    @PostMapping("/sewa/{id}/batal")
    public String batal(@PathVariable long id, HttpSession session, RedirectAttributes ra) {
        if (!Akses.cek(session, "Pelanggan")) return "redirect:/login";
        // TODO: Pelanggan.batalkanSewa(id) -> lepaskan jadwal.
        ra.addFlashAttribute("galat", "Belum diimplementasikan: kerjakan method ini.");
        return "redirect:/riwayat";
    }
}
