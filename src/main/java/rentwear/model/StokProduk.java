package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class StokProduk
 *
 * ATRIBUT (sesuai class diagram):
 *   - idStok: int
 *   - ukuran: String
 *   - jumlahTotal: int
 *   - jumlahRusak: int   (PRIVATE, tidak boleh negatif)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + getJumlahTersedia(): int   -> jumlahTotal - jumlahRusak
 *   + tambahStok(jumlah: int): void
 *   + kurangiStok(jumlah: int): void   -> tolak bila hasilnya negatif
 *   + tandaiRusak(jumlah: int): void   -> tolak bila melebihi stok yang ada
 *
 * CATATAN:
 *   - OOP: Encapsulation (jaga stok tidak negatif). Composition dengan Produk (ikut hilang bila produk dihapus).
 *   - FR-07. Halaman admin: kelola stok per ukuran.
 */
public class StokProduk {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
