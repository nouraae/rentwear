package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class Penyewaan
 *
 * ATRIBUT (sesuai class diagram):
 *   - idSewa: int
 *   - tglMulai: LocalDate
 *   - tglSelesai: LocalDate
 *   - status: StatusSewa   (PRIVATE, composition 1 : 1)
 *   - daftarItem: List<ItemSewa>   (composition 1 : 1..*)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + tambahItem(produk: Produk, ukuran: String, jumlah: int): boolean   -> panggil ManajerKetersediaan.cekKetersediaan()
 *   + hitungDurasi(): int   -> hari antara mulai dan selesai (inklusif)
 *   + hitungTotal(): double   -> jumlahkan item.hitungSubtotal(hari)
 *   + ubahStatus(statusBaru: String): boolean   -> teruskan ke StatusSewa
 *   + batalkan(): boolean   -> hanya bila isDapatDibatalkan(); lepaskan jadwal
 *
 * CATATAN:
 *   - OOP: Encapsulation (status), Polymorphism (lewat ItemSewa), Composition.
 *   - Dependency ke ManajerKetersediaan (modul Ketersediaan). Relasi: Pelanggan 1--0..* Penyewaan; Penyewaan 1--0..1 Transaksi; Penyewaan 1--0..1 DataPengembalian.
 *   - FR-10, FR-11. Halaman: #/produk/{id} (pesan), #/riwayat.
 */
public class Penyewaan {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
