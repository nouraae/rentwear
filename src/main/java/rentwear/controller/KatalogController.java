package rentwear.controller;

import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.dev.DataTiruan;
import rentwear.model.PanduanUkuran;
import rentwear.model.UkuranPelanggan;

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
        Map<String, Object> p = DataTiruan.produk(id(req));
        req.setAttribute("p", p);
        isiRekomendasi(req, p);
        return tampil(req, "produk-detail");
    }

    /**
     * FR-09: Menampilkan rekomendasi ukuran bagi pelanggan
     * yang sudah mengisi ukuran dan produk memiliki panduan ukuran.
     * Jika database tidak dapat dibaca, rekomendasi dilewati.
     */
    private static void isiRekomendasi(HttpServletRequest req, Map<String, Object> p) {
        if (!cek(req, "Pelanggan")) {
            return;
        }

        PanduanUkuran panduan = PanduanUkuran.untukJenis((String) p.get("jenis"));
        if (panduan == null) {
            return;
        }

        try {
            Integer idPengguna = (Integer) req.getSession().getAttribute("idPengguna");
            UkuranPelanggan ukuran = UkuranPelanggan.ambil(idPengguna);
            if (ukuran != null) {
                req.setAttribute("rekomendasi", panduan.tentukanUkuran(ukuran));
            }
        } catch (IllegalStateException e) {
            // Lewati rekomendasi jika database tidak dapat dibaca.
        }
    }
}
