package rentwear.model;

/**
 * PJ     : 
 * Rancangan: abstract class Pengguna
 *
 * ATRIBUT (sesuai class diagram):
 *   - idPengguna: int
 *   - nama: String
 *   - email: String
 *   - kataSandi: String  (PRIVATE, simpan dalam bentuk HASH, BCrypt: BCrypt.hashpw(sandi, BCrypt.gensalt()) dan BCrypt.checkpw(sandi, hash))
 *   - noTelepon: String
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + masuk(email: String, kataSandi: String): boolean   -> cocokkan kredensial, kata sandi tidak pernah dibaca dari luar
 *   + keluar(): void
 *   + ubahProfil(nama: String, noTelepon: String): void
 *   + getPeran(): String   -> ABSTRAK, di-override Pelanggan & Admin
 *   + getter publik, setNama(), setKataSandi() (di dalamnya di-hash)
 *
 * CATATAN:
 *   - OOP: Abstraction (kelas abstrak), Encapsulation (kataSandi private), Inheritance (induk Pelanggan & Admin).
 *   - Pelanggan dan Admin tersimpan di satu tabel `pengguna` (kolom peran membedakan); baca/tulis lewat JDBC (Koneksi.buka(), PreparedStatement).
 *   - Validasi email unik dan kata sandi minimal 6 karakter ada di Pelanggan.registrasi().
 *   - Dipakai semua halaman lewat getPeran() untuk hak akses (kontrak dengan semua anggota).
 */
public class Pengguna {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
