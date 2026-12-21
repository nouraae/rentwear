package rentwear.service;

/**
 * PJ     : 
 * Rancangan: @Service AuthService
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   registrasi (validasi email unik, sandi >= 6, hash)
 *   login -> cocokkan kredensial, isi HttpSession (peran, nama)
 *   logout -> session.invalidate()
 *   ubahProfil, perbaruiUkuran (dipanggil UkuranController, Paket 4)
 *
 * CATATAN:
 *   - Dipanggil AuthController: POST /daftar, POST /login, GET /keluar, POST /profil.
 */
public class AuthService {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
