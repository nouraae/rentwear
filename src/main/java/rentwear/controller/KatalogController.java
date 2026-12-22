package rentwear.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.dev.DataTiruan;

/**
 * PJ: (Paket Produk & Katalog: FR-04, FR-05; bagian stok di detail = Paket Ketersediaan; rekomendasi ukuran = Paket Ukuran)
 * Halaman: katalog.jsp (GET /), produk-detail.jsp (GET /produk?id=1)
 * FR-09: isi atribut "rekomendasi" (label ukuran pelanggan) bila pelanggan login dan sudah punya ukuran;
 *        "peringatan" datang dari SewaController (lewat session, sudah dibaca oleh tampil()).
 * TODO katalog: Katalog.cariProduk / filterProduk / urutkanHarga; bila sesuai=true panggil
 *      Katalog.filterSesuaiUkuran(ukuran pelanggan) (PanduanUkuran, Paket Ukuran).
 *      Parameter: q, kategori, ukuran, hargaMaks, urut, sesuai.
 * TODO detail: ambil produk asli; tampilkan stok sisa per ukuran dari ManajerKetersediaan.hitungSisaStok();
 *      rekomendasi ukuran dari produk.getPanduanUkuran().tentukanUkuran() (Paket Ukuran);
 *      spesifikasi dari Produk.ambilDetail() (Paket Produk). Lempar BisnisException bila id tidak ada.
 */
@Controller
public class KatalogController extends BaseController {

    @GetMapping("/")
    public String katalog(HttpServletRequest req) {
        // TODO: ganti DataTiruan.produk() dengan hasil Katalog (cari/filter/urut).
        req.setAttribute("produk", DataTiruan.produk());
        return tampil(req, "katalog");
    }

    @GetMapping("/produk")
    public String detail(HttpServletRequest req) {
        // TODO: ganti DataTiruan.produk(id) dengan data asli dari database.
        req.setAttribute("p", DataTiruan.produk(id(req)));
        return tampil(req, "produk-detail");
    }
}
