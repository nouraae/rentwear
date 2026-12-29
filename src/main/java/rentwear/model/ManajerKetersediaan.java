
package rentwear.model;

import rentwear.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ManajerKetersediaan {

    public int hitungSisaStok(
            Produk produk,
            String ukuran,
            LocalDate mulai,
            LocalDate selesai) {

        if (produk == null || ukuran == null
                || mulai == null || selesai == null
                || selesai.isBefore(mulai)) {
            throw new IllegalArgumentException("Parameter tidak valid.");
        }

        String sqlStok = """
            SELECT jumlah_total, jumlah_rusak
            FROM stok_produk
            WHERE id_produk = ? AND ukuran = ?
            """;

        String sqlJadwal = """
            SELECT COALESCE(SUM(jumlah), 0) AS total_sewa
            FROM jadwal_sewa
            WHERE id_produk = ?
              AND ukuran = ?
              AND tgl_mulai <= ?
              AND tgl_selesai >= ?
            """;

        try (Connection conn = Koneksi.buka()) {

            int stokLayak;

            try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                ps.setInt(1, produk.getIdProduk());
                ps.setString(2, ukuran);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return 0;
                    }

                    stokLayak = rs.getInt("jumlah_total")
                            - rs.getInt("jumlah_rusak");
                }
            }

            int totalReservasi;

            try (PreparedStatement ps = conn.prepareStatement(sqlJadwal)) {
                ps.setInt(1, produk.getIdProduk());
                ps.setString(2, ukuran);
                ps.setDate(3, java.sql.Date.valueOf(selesai));
                ps.setDate(4, java.sql.Date.valueOf(mulai));

                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    totalReservasi = rs.getInt("total_sewa");
                }
            }

            return Math.max(0, stokLayak - totalReservasi);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Gagal menghitung sisa stok.", e);
        }
    }

    public boolean cekKetersediaan(
            Produk produk,
            String ukuran,
            LocalDate mulai,
            LocalDate selesai,
            int jumlah) {

        if (jumlah <= 0) {
            return false;
        }

        return hitungSisaStok(
                produk, ukuran, mulai, selesai) >= jumlah;
    }

    public JadwalSewa reservasi(
            ItemSewa item,
            LocalDate mulai,
            LocalDate selesai) {

        if (item == null || mulai == null || selesai == null
                || selesai.isBefore(mulai)) {
            throw new IllegalArgumentException("Data reservasi tidak valid.");
        }

        Produk produk = item.getProduk();
        String ukuran = item.getUkuran();
        int jumlah = item.getJumlah();

        if (produk == null || jumlah <= 0) {
            throw new IllegalArgumentException("Item sewa tidak valid.");
        }

        try (Connection conn = Koneksi.buka()) {
            conn.setAutoCommit(false);

            try {
                if (!cekKetersediaan(
                        produk, ukuran, mulai, selesai, jumlah)) {
                    throw new IllegalStateException(
                            "Stok tidak mencukupi.");
                }

                String sql = """
                    INSERT INTO jadwal_sewa
                    (id_produk, ukuran, jumlah, tgl_mulai, tgl_selesai)
                    VALUES (?, ?, ?, ?, ?)
                    """;

                int idJadwal;

                try (PreparedStatement ps = conn.prepareStatement(
                        sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, produk.getIdProduk());
                    ps.setString(2, ukuran);
                    ps.setInt(3, jumlah);
                    ps.setDate(4, java.sql.Date.valueOf(mulai));
                    ps.setDate(5, java.sql.Date.valueOf(selesai));

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "ID jadwal gagal dibuat.");
                        }

                        idJadwal = rs.getInt(1);
                    }
                }

                conn.commit();

                JadwalSewa jadwal = new JadwalSewa(
                        idJadwal, produk.getIdProduk(),
                        ukuran, jumlah, mulai, selesai);

                return jadwal;

            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Gagal menyimpan reservasi.", e);
        }
    }

    public void lepaskanJadwal(ItemSewa item) {

        if (item == null) {
            throw new IllegalArgumentException("Item sewa tidak valid.");
        }

        throw new UnsupportedOperationException(
                "Integrasikan ID jadwal/penyewaan dari modul Penyewaan.");
    }
}
