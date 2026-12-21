package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class ItemSewa
 *
 * ATRIBUT (sesuai class diagram):
 *   - ukuran: String
 *   - jumlah: int
 *   - hargaSewaHarian: double   (+ relasi association ke Produk 0..* : 1)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + hitungSubtotal(hari: int): double   -> produk.hitungHargaSewa(hari) x jumlah  (POLIMORFIK)
 *
 * CATATAN:
 *   - Tidak boleh berdiri tanpa Penyewaan (composition).
 *   - Jangan pakai if/else jenis produk; cukup panggil produk.hitungHargaSewa().
 */
public class ItemSewa {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
