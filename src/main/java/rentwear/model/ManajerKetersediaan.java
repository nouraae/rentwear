package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class ManajerKetersediaan
 *
 * ATRIBUT (sesuai class diagram):
 *   (tanpa atribut khusus; bergantung pada Produk, StokProduk, JadwalSewa; data dibaca lewat JDBC (Koneksi.buka()))
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + hitungSisaStok(produk, ukuran, mulai, selesai): int   -> stok layak sewa - total reservasi yang bentrok
 *   + cekKetersediaan(produk, ukuran, mulai, selesai, jumlah): boolean   -> sisa >= jumlah
 *   + reservasi(item: ItemSewa, mulai, selesai): JadwalSewa
 *   + lepaskanJadwal(item: ItemSewa): void   -> dipanggil saat batal / dikembalikan
 *
 * CATATAN:
 *   - Fitur unggulan #1 (FR-06). Dependency: Penyewaan (modul Penyewaan) cukup memanggil cekKetersediaan() dan reservasi() tanpa tahu hitungannya.
 *   - Dependency ke StokProduk dan JadwalSewa.
 *   - Dipakai juga KatalogController untuk menampilkan sisa stok di /produk?id=... dan AdminController.
 */
public class ManajerKetersediaan {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
