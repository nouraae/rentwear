package rentwear.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import rentwear.config.Koneksi;
import rentwear.exception.BisnisException;

/**
 * PJ: Naura (FR-08)
 * Mengelola data ukuran tubuh pelanggan, validasi,
 * serta penyimpanan dan pengambilan data melalui JDBC.
 */
public class UkuranPelanggan {
    // Batas ukuran tubuh dalam cm
    private static final double TINGGI_MIN = 120;
    private static final double TINGGI_MAKS = 220;

    private static final double DADA_MIN = 60;
    private static final double DADA_MAKS = 140;

    private static final double PINGGANG_MIN = 50;
    private static final double PINGGANG_MAKS = 130;

    private static final double PINGGUL_MIN = 70;
    private static final double PINGGUL_MAKS = 150;

    private double tinggiBadan;
    private double lingkarDada;
    private double lingkarPinggang;
    private double lingkarPinggul;

    public UkuranPelanggan() {
    }

    public UkuranPelanggan(double tinggi, double dada, double pinggang, double pinggul) {
        perbarui(tinggi, dada, pinggang, pinggul);
    }

    // Memperbarui ukuran dengan validasi
    public void perbarui(double tinggi, double dada, double pinggang, double pinggul) {

        // Menyimpan nilai sebelumnya
        double tinggiLama = tinggiBadan;
        double dadaLama = lingkarDada;
        double pinggangLama = lingkarPinggang;
        double pinggulLama = lingkarPinggul;

        // Memasukkan nilai baru
        tinggiBadan = tinggi;
        lingkarDada = dada;
        lingkarPinggang = pinggang;
        lingkarPinggul = pinggul;

        if (!validasi()) {
            // Mengembalikan nilai sebelumnya
            tinggiBadan = tinggiLama;
            lingkarDada = dadaLama;
            lingkarPinggang = pinggangLama;
            lingkarPinggul = pinggulLama;

            throw new BisnisException(
                "Ukuran tidak wajar. Isi dalam cm: tinggi "
                + (int) TINGGI_MIN + "-" + (int) TINGGI_MAKS
                + ", dada " + (int) DADA_MIN + "-" + (int) DADA_MAKS
                + ", pinggang " + (int) PINGGANG_MIN + "-" + (int) PINGGANG_MAKS
                + ", pinggul " + (int) PINGGUL_MIN + "-" + (int) PINGGUL_MAKS
                + "."
            );
        }
    }

    // Memeriksa seluruh ukuran tubuh
    private boolean validasi() {
        return dalam(tinggiBadan, TINGGI_MIN, TINGGI_MAKS)
            && dalam(lingkarDada, DADA_MIN, DADA_MAKS)
            && dalam(lingkarPinggang, PINGGANG_MIN, PINGGANG_MAKS)
            && dalam(lingkarPinggul, PINGGUL_MIN, PINGGUL_MAKS);
    }

    private static boolean dalam(double nilai, double min, double maks) {
        return nilai >= min && nilai <= maks;
    }

    // Getter
    public double getTinggiBadan() {
        return tinggiBadan;
    }

    public double getLingkarDada() {
        return lingkarDada;
    }

    public double getLingkarPinggang() {
        return lingkarPinggang;
    }

    public double getLingkarPinggul() {
        return lingkarPinggul;
    }

    // Pengambilan data dari database
    public static UkuranPelanggan ambil(int idPelanggan) {
        String sql = """
            SELECT tinggi_badan, lingkar_dada, lingkar_pinggang, lingkar_pinggul
            FROM ukuran_pelanggan
            WHERE id_pelanggan = ?
            """;

        try (Connection conn = Koneksi.buka();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPelanggan);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                UkuranPelanggan ukuran = new UkuranPelanggan();

                ukuran.tinggiBadan = rs.getDouble("tinggi_badan");
                ukuran.lingkarDada = rs.getDouble("lingkar_dada");
                ukuran.lingkarPinggang = rs.getDouble("lingkar_pinggang");
                ukuran.lingkarPinggul = rs.getDouble("lingkar_pinggul");

                return ukuran;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Gagal membaca ukuran dari database.", e
            );
        }
    }

    // Penyimpanan data ke database
    public void simpan(int idPelanggan) {
        String sql = """
            INSERT INTO ukuran_pelanggan
                (id_pelanggan, tinggi_badan, lingkar_dada, lingkar_pinggang, lingkar_pinggul)
            VALUES (?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                tinggi_badan = VALUES(tinggi_badan),
                lingkar_dada = VALUES(lingkar_dada),
                lingkar_pinggang = VALUES(lingkar_pinggang),
                lingkar_pinggul = VALUES(lingkar_pinggul)
            """;

        try (Connection conn = Koneksi.buka();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPelanggan);
            ps.setDouble(2, tinggiBadan);
            ps.setDouble(3, lingkarDada);
            ps.setDouble(4, lingkarPinggang);
            ps.setDouble(5, lingkarPinggul);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Gagal menyimpan ukuran ke database.", e
            );
        }
    }
}