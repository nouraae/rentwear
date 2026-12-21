package rentwear.model;

/**
 * PJ     : 
 * Rancangan: abstract class Pembayaran
 *
 * ATRIBUT (sesuai class diagram):
 *   # idPembayaran: int
 *   # nominal: double   (PROTECTED, diwarisi subkelas)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + bayar(): boolean   -> ABSTRAK
 *   + getMetodeBayar(): String   -> ABSTRAK
 *   + getNominal(): double
 *
 * CATATAN:
 *   - OOP: Abstraction + Polymorphism. Transaksi cukup memanggil bayar() tanpa peduli metodenya.
 *   - Catatan: Tabel 2.4 halaman 14 menyebut BayarDiTempat, tetapi class diagram hanya punya DompetDigital dan TransferBank; sepakati dulu sebelum menambahnya.
 */
public class Pembayaran {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
