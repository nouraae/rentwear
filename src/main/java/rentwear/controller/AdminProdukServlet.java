package rentwear.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import rentwear.dev.DataTiruan;

/**
 * PJ: (FR-03)
 * Halaman: admin/produk.jsp (tabel + form tambah/ubah).
 *   GET  /admin/produk        daftar produk
 *   POST /admin/produk        simpan (id kosong = tambah, id terisi = ubah)
 *   POST /admin/produk/hapus  hapus (parameter id)
 * TODO: Admin.tambahProduk / ubahProduk / hapusProduk -> Katalog. Pilih subkelas (Gaun/Jas/PakaianAdat/Aksesoris)
 *       berdasarkan parameter jenis, isi atribut khusus tiap jenis.
 *       Parameter simpan: id, jenis (GAUN/JAS/ADAT/AKSESORIS), nama, kategori, warna, hargaDasar, bahan, atribut,
 *       biayaPembersihan (jas), stokS, stokM, stokL, stokXL, stokAll (jumlah stok awal per ukuran).
 */
@WebServlet({ "/admin/produk", "/admin/produk/hapus" })
public class AdminProdukServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        req.setAttribute("produk", DataTiruan.produk());
        tampil(req, resp, "admin/produk");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!cek(req, "Admin")) { alihkan(req, resp, "/login"); return; }
        belumJadi(req);
        alihkan(req, resp, "/admin/produk");
    }
}
