package rentwear.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import rentwear.config.Koneksi;

public class Pelanggan extends Pengguna {

    private String alamat;
    private UkuranPelanggan ukuran;

    public Pelanggan() {
        super();
    }

    public Pelanggan(int idPengguna, String nama, String email,
                     String kataSandi, String noTelepon,
                     String alamat) {
        super(idPengguna, nama, email, kataSandi, noTelepon);
        this.alamat = alamat;
    }

    public boolean registrasi(String nama, String email,
                              String kataSandi, String noTelepon) {

        if (nama == null || nama.isBlank()
                || email == null || email.isBlank()
                || kataSandi == null || kataSandi.length() < 6) {
            throw new IllegalArgumentException(
                "Lengkapi data dan gunakan kata sandi minimal 6 karakter."
            );
        }

        String cekEmail = "SELECT id_pengguna FROM pengguna WHERE email = ?";

        try (Connection conn = Koneksi.buka();
             PreparedStatement cek = conn.prepareStatement(cekEmail)) {

            cek.setString(1, email.trim());

            try (ResultSet rs = cek.executeQuery()) {
                if (rs.next()) {
                    return false;
                }
            }

            setNama(nama.trim());
            setEmail(email.trim());
            setKataSandi(kataSandi);
            setNoTelepon(noTelepon);

            String sql = """
                INSERT INTO pengguna
                    (peran, nama, email, kata_sandi, no_telepon)
                VALUES (?, ?, ?, ?, ?)
                """;

            try (PreparedStatement ps = conn.prepareStatement(
                    sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, getPeran());
                ps.setString(2, getNama());
                ps.setString(3, getEmail());
                ps.setString(4, getKataSandi());
                ps.setString(5, getNoTelepon());

                int hasil = ps.executeUpdate();

                if (hasil > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            setIdPengguna(keys.getInt(1));
                        }
                    }
                    return true;
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Gagal melakukan registrasi pelanggan.", e
            );
        }

        return false;
    }

    @Override
    public String getPeran() {
        return "Pelanggan";
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public UkuranPelanggan getUkuran() {
        return ukuran;
    }

    public void setUkuran(UkuranPelanggan ukuran) {
        this.ukuran = ukuran;
    }
}