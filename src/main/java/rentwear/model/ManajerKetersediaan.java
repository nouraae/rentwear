
package rentwear.model;

import rentwear.config.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.TreeMap;

public class ManajerKetersediaan {

    /**
     * Menghitung stok yang masih tersedia pada rentang tanggal tertentu.
     * Perhitungan menggunakan jumlah reservasi terbanyak yang berlangsung
     * secara bersamaan, bukan menjumlahkan seluruh jadwal yang bersinggungan.
     */
    public int hitungSisaStok(
            Produk produk,
            String ukuran,
            LocalDate mulai,
            LocalDate selesai) {

        validasiTanggal(produk, ukuran, mulai, selesai);

        try (Connection conn = Koneksi.buka()) {
            return hitungSisaStok(conn, produk, ukuran, mulai, selesai);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal menghitung sisa stok.", e);
        }
    }

    /**
     * Versi internal agar pengecekan reservasi dapat memakai koneksi
     * transaksi yang sama.
     */
    private int hitungSisaStok(
            Connection conn,
            Produk produk,
            String ukuran,
            LocalDate mulai,
            LocalDate selesai) throws SQLException {

        String sqlStok = """
            SELECT jumlah_total, jumlah_rusak
            FROM stok_produk
            WHERE id_produk = ? AND ukuran = ?
            """;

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

        String sqlJadwal = """
            SELECT jumlah, tgl_mulai, tgl_selesai
            FROM jadwal_sewa
            WHERE id_produk = ?
              AND ukuran = ?
              AND tgl_mulai <= ?
              AND tgl_selesai >= ?
            """;

        /*
         * TreeMap menyimpan perubahan jumlah barang yang sedang disewa.
         * +jumlah pada tanggal mulai dan -jumlah pada sehari setelah
         * tanggal selesai karena tanggal sewa dihitung inklusif.
         */
        TreeMap<LocalDate, Integer> perubahan = new TreeMap<>();

        try (PreparedStatement ps = conn.prepareStatement(sqlJadwal)) {
            ps.setInt(1, produk.getIdProduk());
            ps.setString(2, ukuran);
            ps.setDate(3, java.sql.Date.valueOf(selesai));
            ps.setDate(4, java.sql.Date.valueOf(mulai));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int jumlah = rs.getInt("jumlah");

                    LocalDate awalJadwal =
                            rs.getDate("tgl_mulai").toLocalDate();
                    LocalDate akhirJadwal =
                            rs.getDate("tgl_selesai").toLocalDate();

                    LocalDate awalHitung =
                            awalJadwal.isBefore(mulai) ? mulai : awalJadwal;

                    LocalDate akhirHitung =
                            akhirJadwal.isAfter(selesai) ? selesai : akhirJadwal;

                    perubahan.merge(awalHitung, jumlah, Integer::sum);
                    perubahan.merge(
                            akhirHitung.plusDays(1),
                            -jumlah,
                            Integer::sum);
                }
            }
        }

        int sedangDisewa = 0;
        int maksimumDisewa = 0;

        for (int perubahanJumlah : perubahan.values()) {
            sedangDisewa += perubahanJumlah;
            maksimumDisewa = Math.max(maksimumDisewa, sedangDisewa);
        }

        return Math.max(0, stokLayak - maksimumDisewa);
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

    /**
     * Menyimpan jadwal reservasi.
     * Baris stok dikunci terlebih dahulu agar dua transaksi tidak
     * melakukan reservasi stok yang sama secara bersamaan.
     */
    public JadwalSewa reservasi(
            ItemSewa item,
            LocalDate mulai,
            LocalDate selesai) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Item sewa tidak boleh kosong.");
        }

        Produk produk = item.getProduk();
        String ukuran = item.getUkuran();
        int jumlah = item.getJumlah();

        validasiTanggal(produk, ukuran, mulai, selesai);

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah reservasi harus lebih dari 0.");
        }

        if (item.getIdSewa() <= 0) {
            throw new IllegalStateException(
                    "ID penyewaan belum tersedia. Simpan pesanan terlebih dahulu.");
        }

        String sqlKunciStok = """
            SELECT jumlah_total, jumlah_rusak
            FROM stok_produk
            WHERE id_produk = ? AND ukuran = ?
            FOR UPDATE
            """;

        String sqlInsert = """
            INSERT INTO jadwal_sewa
            (id_produk, ukuran, jumlah, tgl_mulai, tgl_selesai, id_sewa)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = Koneksi.buka()) {
            conn.setAutoCommit(false);

            try {
                // Kunci stok produk dan ukuran terkait.
                boolean stokAda;

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlKunciStok)) {

                    ps.setInt(1, produk.getIdProduk());
                    ps.setString(2, ukuran);

                    try (ResultSet rs = ps.executeQuery()) {
                        stokAda = rs.next();
                    }
                }

                if (!stokAda) {
                    throw new IllegalStateException(
                            "Data stok untuk produk dan ukuran tersebut tidak ditemukan.");
                }

                // Pengecekan memakai koneksi transaksi yang sama.
                int sisaStok = hitungSisaStok(
                        conn, produk, ukuran, mulai, selesai);

                if (sisaStok < jumlah) {
                    throw new IllegalStateException(
                            "Stok tidak mencukupi untuk tanggal yang dipilih.");
                }

                int idJadwal;

                try (PreparedStatement ps = conn.prepareStatement(
                        sqlInsert, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, produk.getIdProduk());
                    ps.setString(2, ukuran);
                    ps.setInt(3, jumlah);
                    ps.setDate(4, java.sql.Date.valueOf(mulai));
                    ps.setDate(5, java.sql.Date.valueOf(selesai));
                    ps.setInt(6, item.getIdSewa());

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

                return new JadwalSewa(
                        idJadwal,
                        ukuran,
                        jumlah,
                        mulai,
                        selesai);

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal menyimpan reservasi.", e);
        }
    }

    /**
     * Menghapus jadwal milik item penyewaan terkait.
     */
    public void lepaskanJadwal(ItemSewa item) {

        if (item == null || item.getProduk() == null) {
            throw new IllegalArgumentException(
                    "Item sewa tidak valid.");
        }

        if (item.getIdSewa() <= 0) {
            return;
        }

        String sql = """
            DELETE FROM jadwal_sewa
            WHERE id_sewa = ?
              AND id_produk = ?
              AND ukuran = ?
            """;

        try (Connection conn = Koneksi.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, item.getIdSewa());
            ps.setInt(2, item.getProduk().getIdProduk());
            ps.setString(3, item.getUkuran());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal melepas jadwal penyewaan.", e);
        }
    }

    private void validasiTanggal(
            Produk produk,
            String ukuran,
            LocalDate mulai,
            LocalDate selesai) {

        if (produk == null
                || ukuran == null
                || ukuran.isBlank()
                || mulai == null
                || selesai == null
                || selesai.isBefore(mulai)) {

            throw new IllegalArgumentException(
                    "Parameter ketersediaan tidak valid.");
        }
    }
}
