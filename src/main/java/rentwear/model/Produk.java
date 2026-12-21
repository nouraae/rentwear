package rentwear.model;

/**
 * PJ     : 
 * Rancangan: abstract class Produk
 *
 * ATRIBUT (sesuai class diagram):
 *   # idProduk: int
 *   # nama: String
 *   # kategori: String
 *   # warna: String
 *   # hargaDasar: double
 *   # daftarUkuran: List<String>
 *   # daftarStok: List<StokProduk>   (composition 1 : 1..*)
 *   # daftarJadwal: List<JadwalSewa>   (composition 1 : 0..*)   (semua PROTECTED agar bisa dipakai subkelas)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + cariStok(ukuran: String): StokProduk
 *   + isAllSize(): boolean   -> bawaan false, di-override Aksesoris
 *   + hitungHargaSewa(hari: int): double   -> ABSTRAK
 *   + ambilDetail(): String   -> ABSTRAK
 *   + getPanduanUkuran(): PanduanUkuran   -> ABSTRAK
 *   + getter publik
 *
 * CATATAN:
 *   - OOP: Abstraction + Inheritance + Polymorphism. Tidak ada pakaian "umum": tiap jenis punya tarif, detail, dan panduan ukuran sendiri.
 *   - Gaun/Jas/PakaianAdat/Aksesoris tersimpan satu tabel `produk` (kolom jenis membedakan); baca/tulis lewat JDBC.
 *   - Dipanggil ItemSewa.hitungSubtotal() (modul Penyewaan) lewat hitungHargaSewa() -> jangan ubah signature tanpa kabar.
 */
public class Produk {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
