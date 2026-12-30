package rentwear.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import rentwear.dev.DataTiruan;

/**
 * Semua halaman Admin dalam satu controller (semua rute diawali /admin, hanya untuk peran Admin).
 * Dikelompokkan per paket; tiap bagian punya PJ sendiri.
 */
@Controller
@RequestMapping("/admin")
public class AdminController extends BaseController {

    // ======================= Paket 5 Penyewaan (FR-14) =======================
    // Halaman: admin/dashboard.jsp (daftar pesanan + serahkan / catat pengembalian).
    //   GET  /admin                  daftar pesanan
    //   POST /admin/sewa/serahkan    parameter id
    //   POST /admin/sewa/kembali     parameter id, tglKembali, kondisi
    // TODO: serahkan -> Penyewaan.ubahStatus(SEDANG_DISEWA); kembali -> Admin.catatPengembalian(DataPengembalian)
    //       (hitung denda telat dan biaya kerusakan, lepaskan jadwal, status DIKEMBALIKAN).

    @GetMapping("")
    public String dashboard(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("daftar", DataTiruan.riwayat());
        return tampil(req, "admin/dashboard");
    }

    @PostMapping({ "/sewa/serahkan", "/sewa/kembali" })
    public String ubahStatusSewa(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        belumJadi(req);
        return alihkan("/admin");
    }

    // ======================= Paket 2 Produk (FR-03) =======================
    // Milla: CRUD produk dan stok awal yang disediakan pada form produk.
    private final rentwear.model.Katalog katalogProduk = new rentwear.model.Katalog();

    @GetMapping("/produk")
    public String daftarProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        List<Map<String, Object>> daftar = new java.util.ArrayList<>();
        for (rentwear.model.Produk p : katalogProduk.semuaProduk()) {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", p.getIdProduk()); m.put("jenis", p.getJenis()); m.put("nama", p.getNama());
            m.put("kategori", p.getKategori()); m.put("warna", p.getWarna());
            m.put("hargaDasar", p.getHargaDasar()); m.put("gambar", p.getGambar());
            m.put("stok", katalogProduk.ambilStok(p.getIdProduk()));
            if (p instanceof rentwear.model.Gaun x) { m.put("bahan",x.getBahan()); m.put("atribut",x.getModel()); }
            else if (p instanceof rentwear.model.Jas x) { m.put("bahan",x.getBahan()); m.put("atribut",x.getJenisJas()); m.put("biayaPembersihan",x.getBiayaPembersihan()); }
            else if (p instanceof rentwear.model.PakaianAdat x) { m.put("bahan",x.getBahan()); m.put("atribut",x.getAsalDaerah()); }
            else if (p instanceof rentwear.model.Aksesoris x) { m.put("atribut",x.getJenisAksesoris()); }
            daftar.add(m);
        }
        req.setAttribute("produk", daftar);
        return tampil(req, "admin/produk");
    }

    @PostMapping("/produk")
    public String simpanProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        try {
            String jenis = wajib(req, "jenis").toUpperCase(java.util.Locale.ROOT);
            String nama = wajib(req, "nama");
            String kategori = wajib(req, "kategori");
            String warna = wajib(req, "warna");
            double harga = angkaDesimal(req, "hargaDasar", true);
            String bahan = kosongKeNull(req.getParameter("bahan"));
            String atribut = kosongKeNull(req.getParameter("atribut"));
            double biaya = angkaDesimal(req, "biayaPembersihan", false);
            int id = req.getParameter("id") == null || req.getParameter("id").isBlank() ? 0 : Integer.parseInt(req.getParameter("id"));
            String gambar = gambarDefault(jenis);
            if (id > 0) {
                rentwear.model.Produk lama = katalogProduk.cariById(id);
                if (lama.getJenis().equals(jenis) && lama.getGambar() != null && !lama.getGambar().isBlank()) gambar = lama.getGambar();
            }
            if (harga <= 0) throw new rentwear.exception.BisnisException("Harga dasar harus lebih dari 0.");
            
            rentwear.model.Produk produk = switch (jenis) {
            case "GAUN" -> new rentwear.model.Gaun(
            id, nama, kategori, warna, harga,
            atribut, bahan, gambar
            );

            case "JAS" -> new rentwear.model.Jas(
            id, nama, kategori, warna, harga,
            atribut, bahan, biaya, gambar
            );

            case "ADAT" -> new rentwear.model.PakaianAdat(
            id, nama, kategori, warna, harga,
            atribut, bahan, gambar
            );

            case "AKSESORIS" -> new rentwear.model.Aksesoris(
            id, nama, kategori, warna, harga,
            atribut, gambar
            );

            default -> throw new rentwear.exception.BisnisException(
            "Jenis produk tidak valid."
            );
};

            Map<String,Integer> stok = new java.util.LinkedHashMap<>();
            stok.put("S", angkaBulat(req,"stokS")); stok.put("M", angkaBulat(req,"stokM"));
            stok.put("L", angkaBulat(req,"stokL")); stok.put("XL", angkaBulat(req,"stokXL"));
            stok.put("All", angkaBulat(req,"stokAll"));
            if (id == 0) katalogProduk.tambahProduk(produk, stok);
            else katalogProduk.ubahProduk(produk, stok);
            pesan(req, id == 0 ? "Produk berhasil ditambahkan." : "Produk berhasil diperbarui.");
        } catch (NumberFormatException e) {
            galat(req, "ID, harga, biaya, dan stok harus berupa angka yang valid.");
        } catch (rentwear.exception.BisnisException | IllegalArgumentException e) {
            galat(req, e.getMessage());
        }
        return alihkan("/admin/produk");
    }

    @PostMapping("/produk/hapus")
    public String hapusProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        try {
            katalogProduk.hapusProduk(id(req));
            pesan(req, "Produk berhasil dihapus.");
        } catch (RuntimeException e) {
            galat(req, e.getMessage());
        }
        return alihkan("/admin/produk");
    }

    private static String wajib(HttpServletRequest req, String nama) {
        String nilai = req.getParameter(nama);
        if (nilai == null || nilai.isBlank()) throw new rentwear.exception.BisnisException("Kolom " + nama + " wajib diisi.");
        return nilai.trim();
    }
    private static String kosongKeNull(String nilai) { return nilai == null || nilai.isBlank() ? null : nilai.trim(); }
    private static double angkaDesimal(HttpServletRequest req, String nama, boolean wajib) {
        String v=req.getParameter(nama);
        if (v == null || v.isBlank()) { if (wajib) throw new rentwear.exception.BisnisException("Kolom " + nama + " wajib diisi."); return 0; }
        double n=Double.parseDouble(v); if (n < 0) throw new rentwear.exception.BisnisException(nama + " tidak boleh negatif."); return n;
    }
    private static int angkaBulat(HttpServletRequest req, String nama) {
        String v=req.getParameter(nama); if (v == null || v.isBlank()) return 0;
        int n=Integer.parseInt(v); if (n < 0) throw new rentwear.exception.BisnisException("Stok tidak boleh negatif."); return n;
    }
    private static String gambarDefault(String jenis) {
        return switch (jenis) {
            case "GAUN" -> "img/gaun-satin-navy.svg";
            case "JAS" -> "img/jas-hitam.svg";
            case "ADAT" -> "img/kebaya-jawa.svg";
            case "AKSESORIS" -> "img/clutch.svg";
            default -> "img/butik.png";
        };
    }
    
    // ======================= Paket 3 Ketersediaan (FR-07) =======================
    // Halaman: admin/kalender.jsp (stok per ukuran + kalender pemakaian).
    //   GET  /admin/kalender?id=1       halaman stok dan jadwal produk
    //   POST /admin/kalender/stok       ubah stok (parameter id, ukuran, aksi = tambah | kurangi | rusak, jumlah)
    // TODO: Admin.perbaruiStok / tandaiRusak -> StokProduk.tambahStok/kurangiStok/tandaiRusak (jaga tidak negatif);
    //       Admin.lihatKalender(produk) -> daftar JadwalSewa.

    @GetMapping("/kalender")
    public String kalender(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("p", DataTiruan.produk(id(req)));
        req.setAttribute("jadwal", List.of(Map.of("ukuran", "M", "jumlah", 1, "mulai", "2026-12-20", "selesai", "2026-12-24")));
        return tampil(req, "admin/kalender");
    }

    @PostMapping("/kalender/stok")
    public String ubahStok(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        belumJadi(req);
        return alihkan("/admin/kalender?id=" + req.getParameter("id"));
    }

    // ======================= Paket 6 Pembayaran (FR-13) =======================
    // Halaman: admin/transaksi.jsp
    //   GET  /admin/transaksi              daftar transaksi
    //   POST /admin/transaksi/verifikasi   parameter id, setuju (true / false)
    // TODO: Admin.verifikasiTransaksi(t, setuju) -> Transaksi.verifikasi(); bila LUNAS ubah Penyewaan ke DIPESAN.

    @GetMapping("/transaksi")
    public String daftarTransaksi(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("daftar", DataTiruan.transaksi());
        return tampil(req, "admin/transaksi");
    }

    @PostMapping("/transaksi/verifikasi")
    public String verifikasiTransaksi(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        belumJadi(req);
        return alihkan("/admin/transaksi");
    }
}
