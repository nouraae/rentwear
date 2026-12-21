package rentwear.controller;

import jakarta.servlet.http.HttpSession;

/**
 * Pemeriksaan hak akses sederhana berbasis session (atribut "peran" = "Pelanggan" / "Admin").
 * PJ: - (nilai "peran" berasal dari Pengguna.getPeran() saat login).
 */
final class Akses {
    private Akses() { }

    /** true bila sudah login dengan peran yang diminta. */
    static boolean cek(HttpSession s, String peran) {
        return peran.equals(s.getAttribute("peran"));
    }
}
