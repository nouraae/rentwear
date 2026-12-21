package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class DataPengembalian
 *
 * ATRIBUT (sesuai class diagram):
 *   - idPengembalian: int
 *   - batasKembali: LocalDate
 *   - tglKembali: LocalDate
 *   - kondisi: String   (BAIK / RUSAK_RINGAN / RUSAK_BERAT)
 *   - biayaKerusakan: double
 *   - dendaPerHari: double
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + prosesPengembalian(tglKembali: LocalDate, kondisi: String): void
 *   + terlambat(): boolean
 *   + hitungDendaTelat(): double   -> hari telat x dendaPerHari
 *   + hitungBiayaKerusakan(): double
 *   + hitungTotalBiaya(): double   -> denda + kerusakan
 *
 * CATATAN:
 *   - FR-14. Relasi: Penyewaan 1--0..1; Admin 1--0..* (association).
 *   - Saat dicatat: lepaskan jadwal (ManajerKetersediaan) dan ubah status sewa ke DIKEMBALIKAN.
 *   - Return Tracking (slide): pelanggan melihat batas kembali & keterlambatan di #/riwayat.
 */
public class DataPengembalian {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
