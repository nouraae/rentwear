package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class StatusSewa
 *
 * ATRIBUT (sesuai class diagram):
 *   - status: String   (MENUNGGU_PEMBAYARAN, DIPESAN, SEDANG_DISEWA, DIKEMBALIKAN, DIBATALKAN)
 *   - tglUbah: LocalDate
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + ubahStatus(statusBaru: String): boolean   -> TOLAK perpindahan yang tidak berurutan
 *   + isDapatDibatalkan(): boolean   -> hanya sebelum SEDANG_DISEWA
 *   + tampilkanStatus(): String   -> label bahasa Indonesia
 *
 * CATATAN:
 *   - OOP: Abstraction/Encapsulation: aturan urutan status dikumpulkan di sini, bukan tersebar.
 *   - Urutan: MENUNGGU_PEMBAYARAN -> DIPESAN -> SEDANG_DISEWA -> DIKEMBALIKAN; DIBATALKAN dari dua status awal.
 */
public class StatusSewa {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
