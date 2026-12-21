package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class Pelanggan extends Pengguna
 *
 * ATRIBUT (sesuai class diagram):
 *   - alamat: String
 *   - ukuran: UkuranPelanggan   (composition 1 : 0..1, ikut terhapus bersama akun)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + registrasi(nama, email, kataSandi, noTelepon): boolean   -> validasi email unik & sandi minimal
 *   + lihatKatalog(): List<Produk>   -> diteruskan ke Katalog
 *   + pesanSewa(items: List<ItemSewa>, mulai: LocalDate, selesai: LocalDate): Penyewaan
 *   + checkout(sewa: Penyewaan, pembayaran: Pembayaran): Transaksi
 *   + lihatRiwayatSewa(): List<Penyewaan>
 *   + batalkanSewa(idSewa: int): boolean
 *   + getPeran(): String   -> kembalikan "Pelanggan"
 *
 * CATATAN:
 *   - Method di sini hanya PENGHUBUNG: pekerjaan sebenarnya diteruskan ke kelas milik anggota lain (Katalog, Penyewaan, Transaksi).
 *   - Relasi: 1 Pelanggan -- 0..* Penyewaan (association).
 *   - Halaman terkait: #/daftar, #/masuk, #/profil.
 */
public class Pelanggan {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
