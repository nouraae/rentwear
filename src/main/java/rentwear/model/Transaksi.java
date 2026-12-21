package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class Transaksi
 *
 * ATRIBUT (sesuai class diagram):
 *   - idTransaksi: int
 *   - tglTransaksi: LocalDate
 *   - totalBayar: double
 *   - statusBayar: StatusBayar   (PRIVATE, composition 1 : 1)
 *   - pembayaran: Pembayaran   (association 1 : 0..1)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + prosesPembayaran(): boolean   -> panggil pembayaran.bayar(); status jadi MENUNGGU_VERIFIKASI
 *   + verifikasi(setuju: boolean): void   -> status LUNAS/DITOLAK; bila LUNAS ubah Penyewaan ke DIPESAN
 *   + buatStruk(): String   -> teks struk (id, tanggal, metode, total, status)
 *
 * CATATAN:
 *   - FR-12, FR-13. Kontrak: verifikasi() mengubah status Penyewaan lewat StatusSewa (koordinasi dengan modul Penyewaan).
 *   - Relasi: Penyewaan 1--0..1 Transaksi; Admin 1--0..* Transaksi.
 */
public class Transaksi {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
