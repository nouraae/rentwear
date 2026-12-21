package rentwear.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Koneksi JDBC ke MySQL (XAMPP). Dipakai semua class model yang perlu database:
 *
 *     try (Connection c = Koneksi.buka();
 *          PreparedStatement ps = c.prepareStatement("SELECT * FROM produk WHERE id_produk = ?")) {
 *         ps.setInt(1, id);
 *         ResultSet rs = ps.executeQuery();
 *         ...
 *     }
 *
 * Proses yang mengubah beberapa tabel sekaligus (checkout, reservasi stok, verifikasi pembayaran)
 * dibungkus transaksi agar semuanya berhasil atau semuanya batal:
 *
 *     try (Connection c = Koneksi.buka()) {
 *         c.setAutoCommit(false);
 *         try {
 *             ... beberapa INSERT / UPDATE ...
 *             c.commit();
 *         } catch (SQLException e) { c.rollback(); throw e; }
 *     }
 *
 * Skema tabel: jalankan database/rentwear.sql di phpMyAdmin (lihat README).
 * Bila user/sandi MySQL berbeda, ubah tiga konstanta di bawah (jangan commit sandi pribadi).
 */
public final class Koneksi {
    private static final String URL = "jdbc:mysql://localhost:3306/rentwear?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String SANDI = "";

    private Koneksi() { }

    /** Membuka koneksi baru. Tutup lewat try-with-resources. */
    public static Connection buka() throws SQLException {
        try {
            // driver MySQL 5.x, sama seperti modul (class JDBC)
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL tidak ditemukan", e);
        }
        return DriverManager.getConnection(URL, USER, SANDI);
    }
}
