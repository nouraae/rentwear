package rentwear.model;

/**
 * PJ     : 
 * Rancangan: abstract class Pengguna
 *
 * ATRIBUT (sesuai class diagram):
 *   - idPengguna: int
 *   - nama: String
 *   - email: String
 *   - kataSandi: String  (PRIVATE, simpan dalam bentuk HASH, mis. BCrypt)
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
 *   - Jadikan @Entity dengan @Inheritance (mis. SINGLE_TABLE) + @DiscriminatorColumn agar subkelas tersimpan satu tabel.
 *   - Validasi email unik dan kata sandi minimal 6 karakter ada di AuthService / registrasi().
 *   - Dipakai semua halaman lewat getPeran() untuk hak akses (kontrak dengan semua anggota).
 */
public class Pengguna {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
