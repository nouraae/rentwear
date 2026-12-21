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
 * SARAN PERHITUNGAN DENDA & KERUSAKAN (laporan hanya menyebut atribut dendaPerHari dan biayaKerusakan, rumus belum ditetapkan; sepakati dulu):
 *   - hariTelat      = max(0, tglKembali - batasKembali) dalam hari kalender; kembali tepat di batasKembali = tidak telat.
 *   - dendaPerHari   = SALINAN tarif harian sewa saat pesanan dibuat (jumlah hargaSewaHarian x jumlah semua ItemSewa),
 *                      disimpan di kolom ini agar tidak berubah bila harga produk diubah kemudian.
 *   - hitungDendaTelat() = hariTelat x dendaPerHari   (cocok dengan teks "Ketentuan sewa" di produk-detail.jsp).
 *   - biayaKerusakan = BAIK: 0 | RUSAK_RINGAN: 25% x total sewa | RUSAK_BERAT: 100% x total sewa (persentase usulan, boleh diganti).
 *   - hitungTotalBiaya() = hitungDendaTelat() + hitungBiayaKerusakan()   (ditagih terpisah dari total sewa awal).
 *   - Jas: biayaPembersihan sudah termasuk di total sewa, jangan dihitung lagi di sini.
 *   - Bila rumus berbeda dari usulan ini, ubah juga teks "Keterlambatan dikenai denda..." di produk-detail.jsp (baris ~40).
 *
 * CATATAN:
 *   - FR-14. Relasi: Penyewaan 1--0..1; Admin 1--0..* (association).
 *   - Saat dicatat: lepaskan jadwal (ManajerKetersediaan) dan ubah status sewa ke DIKEMBALIKAN.
 *   - Admin mencatat lewat halaman /admin (form "Catat kembali"). Pengingat jatuh tempo untuk pelanggan tidak ada di laporan (saran pengembangan, Bab 4.2).
 */
public class DataPengembalian {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
