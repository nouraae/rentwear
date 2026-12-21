package rentwear.service;

/**
 * PJ     : 
 * Rancangan: @Service AuthService
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   registrasi (validasi email unik, sandi >= 6, hash)
 *   login -> buat token, simpan sesi (header X-Auth-Token dipakai frontend)
 *   logout, penggunaDari(token)
 *   ubahProfil, perbaruiUkuran
 *
 * CATATAN:
 *   - Frontend memanggil POST /api/auth/registrasi, /auth/login, /auth/logout, GET/PUT /api/profil, PUT /api/profil/ukuran.
 */
public class AuthService {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
