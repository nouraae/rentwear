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
 * PJ: - (Katalog FR-05 = modul Ukuran & Katalog; detail produk FR-04/FR-06 = modul Ketersediaan)
 * Halaman: katalog.jsp, produk-detail.jsp
 * TODO katalog: Katalog.cariProduk / filterProduk / urutkanHarga; bila sesuai=true panggil
 *      Katalog.filterSesuaiUkuran(ukuran pelanggan) (PanduanUkuran, modul Ukuran & Katalog).
 * TODO detail: ambil produk asli; tampilkan stok sisa per ukuran dari ManajerKetersediaan.hitungSisaStok();
 *      rekomendasi ukuran dari produk.getPanduanUkuran().tentukanUkuran() (modul Ukuran & Katalog); spesifikasi dari Produk.ambilDetail() (modul Produk).
 */
@Controller
public class KatalogController {

    @GetMapping("/")
    public String katalog(@RequestParam(required = false) String q, @RequestParam(required = false) String kategori,
                          @RequestParam(required = false) String ukuran, @RequestParam(required = false) Double hargaMaks,
                          @RequestParam(required = false) String urut, @RequestParam(required = false) Boolean sesuai, Model model) {
        // TODO: ganti DataTiruan.produk() dengan hasil Katalog (cari/filter/urut).
        model.addAttribute("produk", DataTiruan.produk());
        return "katalog";
    }

    @GetMapping("/produk/{id}")
    public String detail(@PathVariable long id, Model model) {
        // TODO: ganti dengan Katalog / ProdukRepository. Lempar TidakDitemukanException bila id tidak ada.
        model.addAttribute("p", DataTiruan.produk(id));
        return "produk-detail";
    }
}
