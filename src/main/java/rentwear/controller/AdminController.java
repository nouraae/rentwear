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
    // Halaman: admin/produk.jsp (tabel + form tambah/ubah).
    //   GET  /admin/produk        daftar produk
    //   POST /admin/produk        simpan (id kosong = tambah, id terisi = ubah)
    //   POST /admin/produk/hapus  hapus (parameter id)
    // TODO: Admin.tambahProduk / ubahProduk / hapusProduk -> Katalog. Pilih subkelas (Gaun/Jas/PakaianAdat/Aksesoris)
    //       berdasarkan parameter jenis, isi atribut khusus tiap jenis.
    //       Parameter simpan: id, jenis (GAUN/JAS/ADAT/AKSESORIS), nama, kategori, warna, hargaDasar, bahan, atribut,
    //       biayaPembersihan (jas), stokS, stokM, stokL, stokXL, stokAll (jumlah stok awal per ukuran).

    @GetMapping("/produk")
    public String daftarProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("produk", DataTiruan.produk());
        return tampil(req, "admin/produk");
    }

    @PostMapping({ "/produk", "/produk/hapus" })
    public String simpanProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        belumJadi(req);
        return alihkan("/admin/produk");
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
