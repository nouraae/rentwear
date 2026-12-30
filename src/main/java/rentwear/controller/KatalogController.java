package rentwear.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.exception.BisnisException;
import rentwear.model.Katalog;
import rentwear.model.PanduanUkuran;
import rentwear.model.Produk;
import rentwear.model.UkuranPelanggan;

@Controller
public class KatalogController extends BaseController {
    private final Katalog katalog = new Katalog();

    @GetMapping("/")
    public String katalog(HttpServletRequest req) {
        String q = req.getParameter("q");
        String kategori = req.getParameter("kategori");
        String ukuran = req.getParameter("ukuran");
        String hargaText = req.getParameter("hargaMaks");
        String urut = req.getParameter("urut");
        boolean sesuai = "true".equalsIgnoreCase(req.getParameter("sesuai"));

        double hargaMaks = 0;
        if (hargaText != null && !hargaText.isBlank()) {
            try { hargaMaks = Double.parseDouble(hargaText); }
            catch (NumberFormatException e) { throw new BisnisException("Harga maksimum harus berupa angka."); }
            if (hargaMaks < 0) throw new BisnisException("Harga maksimum tidak boleh negatif.");
        }

        List<Produk> data;
        if (sesuai) {
            if (!cek(req, "Pelanggan")) return alihkan("/login");
            Integer idPengguna = (Integer) req.getSession().getAttribute("idPengguna");
            UkuranPelanggan ukuranPelanggan = UkuranPelanggan.ambil(idPengguna);
            if (ukuranPelanggan == null) throw new BisnisException("Isi ukuran badan terlebih dahulu di menu Ukuran.");
            data = katalog.filterSesuaiUkuran(ukuranPelanggan);
        } else {
            data = katalog.semuaProduk();
        }

        if (q != null && !q.isBlank()) {
            String kata = q.trim().toLowerCase(java.util.Locale.ROOT);
            data.removeIf(p -> !p.getNama().toLowerCase(java.util.Locale.ROOT).contains(kata)
                    && (p.getKategori() == null || !p.getKategori().toLowerCase(java.util.Locale.ROOT).contains(kata))
                    && (p.getWarna() == null || !p.getWarna().toLowerCase(java.util.Locale.ROOT).contains(kata)));
        }
        if (kategori != null && !kategori.isBlank()) data.removeIf(p -> !p.getJenis().equalsIgnoreCase(kategori));
        if (hargaMaks > 0) { final double maks = hargaMaks; data.removeIf(p -> p.getHargaDasar() > maks); }
        if (ukuran != null && !ukuran.isBlank()) {
            final String u = ukuran.trim();
            data.removeIf(p -> katalog.ambilStok(p.getIdProduk()).stream().noneMatch(s -> u.equalsIgnoreCase(String.valueOf(s.get("ukuran"))) && ((Number)s.get("tersedia")).intValue() > 0));
        }
        if ("naik".equalsIgnoreCase(urut)) data.sort(java.util.Comparator.comparingDouble(Produk::getHargaDasar));
        else if ("turun".equalsIgnoreCase(urut)) data.sort(java.util.Comparator.comparingDouble(Produk::getHargaDasar).reversed());

        List<Map<String,Object>> tampilan = new ArrayList<>();
        for (Produk p : data) tampilan.add(petaProduk(p));
        req.setAttribute("produk", tampilan);
        return tampil(req, "katalog");
    }

    @GetMapping("/produk")
    public String detail(HttpServletRequest req) {
        Produk produk = katalog.cariById(id(req));
        Map<String,Object> p = petaProduk(produk);
        req.setAttribute("p", p);
        isiRekomendasi(req, produk);
        return tampil(req, "produk-detail");
    }

    private Map<String,Object> petaProduk(Produk p) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", p.getIdProduk()); m.put("jenis", p.getJenis()); m.put("nama", p.getNama());
        m.put("kategori", p.getKategori()); m.put("warna", p.getWarna()); m.put("hargaDasar", p.getHargaDasar());
        m.put("gambar", p.getGambar() == null || p.getGambar().isBlank() ? "img/butik.png" : p.getGambar());
        m.put("stok", katalog.ambilStok(p.getIdProduk()));
        Map<String,Object> spesifikasi = new LinkedHashMap<>();
        if (p instanceof rentwear.model.Gaun x) { spesifikasi.put("Model",x.getModel()); spesifikasi.put("Bahan",x.getBahan()); }
        else if (p instanceof rentwear.model.Jas x) { spesifikasi.put("Jenis jas",x.getJenisJas()); spesifikasi.put("Bahan",x.getBahan()); spesifikasi.put("Biaya pembersihan",x.getBiayaPembersihan()); }
        else if (p instanceof rentwear.model.PakaianAdat x) { spesifikasi.put("Asal daerah",x.getAsalDaerah()); spesifikasi.put("Bahan",x.getBahan()); spesifikasi.put("Diskon", "10% bila sewa 3 hari atau lebih"); }
        else if (p instanceof rentwear.model.Aksesoris x) { spesifikasi.put("Jenis",x.getJenisAksesoris()); spesifikasi.put("Ukuran","All Size"); }
        m.put("spesifikasi",spesifikasi);
        return m;
    }

    private void isiRekomendasi(HttpServletRequest req, Produk produk) {
        if (!cek(req, "Pelanggan") || produk.getPanduanUkuran() == null) return;
        try {
            Integer idPengguna = (Integer) req.getSession().getAttribute("idPengguna");
            UkuranPelanggan ukuran = UkuranPelanggan.ambil(idPengguna);
            if (ukuran != null) req.setAttribute("rekomendasi", produk.getPanduanUkuran().tentukanUkuran(ukuran));
        } catch (IllegalStateException e) {
            // Rekomendasi dilewati bila tabel ukuran belum dapat dibaca.
        }
    }
}
