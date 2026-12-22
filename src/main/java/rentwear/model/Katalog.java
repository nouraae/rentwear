package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class Katalog   (aggregation dengan Produk 1 : 0..*)
 *
 * ATRIBUT (sesuai class diagram):
 *   - daftarProduk: List<Produk>   (boleh langsung dibaca dari tabel produk lewat JDBC)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + tambahProduk(produk: Produk): void
 *   + hapusProduk(idProduk: int): void
 *   + cariProduk(kataKunci: String): List<Produk>   -> cari di nama / kategori / warna
 *   + filterProduk(kategori: String, ukuran: String, hargaMaks: double): List<Produk>
 *   + urutkanHarga(naik: boolean): List<Produk>
 *   + filterSesuaiUkuran(u: UkuranPelanggan): List<Produk>   -> pakai PanduanUkuran.cocok() (modul Ukuran)
 *
 * CATATAN:
 *   - FR-04, FR-05. Dipanggil KatalogController (GET / dengan parameter q, kategori, ukuran, hargaMaks, urut, sesuai).
 *   - Aggregation: produk tetap ada walau tidak ditampilkan.
 */
public class Katalog {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
