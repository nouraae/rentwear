package rentwear.model;

/**
 * PJ     : 
 * Rancangan: abstract class PanduanUkuran
 *
 * ATRIBUT (sesuai class diagram):
 *   # tabelUkuran: Map<String, double[]>   (label S/M/L/XL -> batas bawah-atas dada, pinggang, pinggul; lihat Tabel 2.2 proposal)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + tentukanUkuran(u: UkuranPelanggan): String   -> ABSTRAK
 *   + cocok(u: UkuranPelanggan, ukuran: String): boolean   -> dengan toleransi
 *   + bandingkanUkuran(u: UkuranPelanggan, ukuran: String): String   -> mis. "terlalu kecil" / "pas" / "terlalu besar"
 *
 * CATATAN:
 *   - OOP: Abstraction + Inheritance + Polymorphism (tentukanUkuran()).
 *   - Dependency ke UkuranPelanggan (baca data tubuh). Hasil cocok() dipakai Katalog.filterSesuaiUkuran() dan peringatan di halaman pemesanan.
 */
public class PanduanUkuran {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
