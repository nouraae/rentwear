
package rentwear.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

import rentwear.config.Koneksi;

public abstract class Pengguna {

    private int idPengguna;
    private String nama;
    private String email;
    private String kataSandi;
    private String noTelepon;

    // Constructor kosong
    public Pengguna() {
    }

    // Constructor dengan parameter
    public Pengguna(int idPengguna, String nama, String email,
                    String kataSandi, String noTelepon) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.email = email;
        this.kataSandi = kataSandi;
        this.noTelepon = noTelepon;
    }

    // Login pengguna
    public boolean masuk(String email, String kataSandi) {

        String sql = "SELECT id_pengguna, nama, email, kata_sandi, no_telepon "
                   + "FROM pengguna WHERE email = ? AND peran = ?";

        try (Connection conn = Koneksi.buka();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, getPeran());

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    String hashPassword = rs.getString("kata_sandi");

                    if (BCrypt.checkpw(kataSandi, hashPassword)) {
                        this.idPengguna = rs.getInt("id_pengguna");
                        this.nama = rs.getString("nama");
                        this.email = rs.getString("email");
                        this.kataSandi = hashPassword;
                        this.noTelepon = rs.getString("no_telepon");

                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Terjadi kesalahan saat melakukan login: " + e.getMessage(), e
            );
        }

        return false;
    }

    // Logout pengguna
    public void keluar() {
        this.idPengguna = 0;
        this.nama = null;
        this.email = null;
        this.kataSandi = null;
        this.noTelepon = null;
    }

    // Mengubah profil pengguna
    public void ubahProfil(String nama, String noTelepon) {

        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }

        String sql = "UPDATE pengguna SET nama = ?, no_telepon = ? "
                   + "WHERE id_pengguna = ? AND peran = ?";

        try (Connection conn = Koneksi.buka();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nama.trim());
            stmt.setString(2, noTelepon);
            stmt.setInt(3, this.idPengguna);
            stmt.setString(4, getPeran());

            int hasil = stmt.executeUpdate();

            if (hasil > 0) {
                this.nama = nama.trim();
                this.noTelepon = noTelepon;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Gagal mengubah profil: " + e.getMessage(), e
            );
        }
    }

    // Mengembalikan peran pengguna
    public abstract String getPeran();

    // Getter dan Setter
    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKataSandi() {
        return kataSandi;
    }

    // Password otomatis dienkripsi menggunakan BCrypt
    public void setKataSandi(String kataSandi) {

        if (kataSandi == null || kataSandi.length() < 6) {
            throw new IllegalArgumentException(
                "Kata sandi minimal 6 karakter."
            );
        }

        this.kataSandi = BCrypt.hashpw(
            kataSandi,
            BCrypt.gensalt()
        );
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }
}