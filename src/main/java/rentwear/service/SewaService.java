package rentwear.service;

/**
 * PJ     : 
 * Rancangan: @Service SewaService
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   pesanSewa(pelanggan, itemInput, mulai, selesai)  -> Penyewaan + reservasi jadwal
 *   riwayat(pelanggan), semua(), ambil(id), ambilMilik(pelanggan, id)
 *   batalkan(...)
 *   checkout(...)  -> membuat Transaksi (bekerja sama dengan modul Pembayaran)
 *   serahkan(id) (status SEDANG_DISEWA), catatPengembalian(...)
 *
 * CATATAN:
 *   - Menjalankan alur dalam satu @Transactional supaya reservasi stok tidak setengah jadi.
 */
public class SewaService {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
