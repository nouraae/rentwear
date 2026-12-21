package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class JadwalSewa
 *
 * ATRIBUT (sesuai class diagram):
 *   - idJadwal: int
 *   - ukuran: String
 *   - jumlah: int
 *   - tglMulai: LocalDate
 *   - tglSelesai: LocalDate
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + bentrok(mulai: LocalDate, selesai: LocalDate): boolean   -> true bila rentang tanggal beririsan (inklusif)
 *
 * CATATAN:
 *   - Satu catatan reservasi satu produk-ukuran. Composition dengan Produk (kalender pemakaian).
 *   - Rumus irisan: tglMulai <= selesai DAN tglSelesai >= mulai.
 */
public class JadwalSewa {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
