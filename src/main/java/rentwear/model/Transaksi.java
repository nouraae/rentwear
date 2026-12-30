package rentwear.model;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import rentwear.config.Koneksi;
import rentwear.config.Tampilan;
import rentwear.exception.BisnisException;

/**
 * PJ: Tiara (FR-12, FR-13)
 * Transaksi pembayaran untuk satu pesanan sewa (Penyewaan 1 -- 0..1 Transaksi).
 *
 * Untuk paket lain:
 *   Pelanggan.checkout(sewa, pembayaran)  -> new Transaksi(sewa, pembayaran), prosesPembayaran(), simpan()
 *   Admin.verifikasiTransaksi(t, setuju)  -> t.verifikasi(setuju)  (langsung tersimpan)
 */
public class Transaksi {
    private static final String PILIH = """
        SELECT t.*, s.id_pelanggan, p.nama
        FROM transaksi t
        JOIN penyewaan s ON s.id_sewa = t.id_sewa
        JOIN pengguna p ON p.id_pengguna = s.id_pelanggan
        """;

    private int idTransaksi;
    private final int idSewa;
    private final int idPelanggan;
    private final String namaPelanggan;
    private LocalDate tglTransaksi;
    private final double totalBayar;
    private final StatusBayar statusBayar;   // composition 1 : 1
    private Pembayaran pembayaran;           // association 1 : 0..1

    /** Transaksi baru untuk sebuah pesanan, belum tersimpan di database. */
    public Transaksi(Penyewaan sewa, Pembayaran pembayaran) {
        if (!StatusSewa.MENUNGGU_PEMBAYARAN.equals(sewa.getStatus())) {
            throw new BisnisException("Pesanan ini tidak sedang menunggu pembayaran.");
        }
        this.idSewa = sewa.getIdSewa();
        this.idPelanggan = sewa.getIdPelanggan();
        this.namaPelanggan = sewa.getNamaPelanggan();
        this.tglTransaksi = LocalDate.now();
        this.totalBayar = sewa.hitungTotal();
        this.statusBayar = new StatusBayar();
        this.pembayaran = pembayaran;
    }

    /** Transaksi yang dibaca dari database. */
    private Transaksi(ResultSet rs) throws SQLException {
        this.idTransaksi = rs.getInt("id_transaksi");
        this.idSewa = rs.getInt("id_sewa");
        this.idPelanggan = rs.getInt("id_pelanggan");
        this.namaPelanggan = rs.getString("nama");
        this.tglTransaksi = rs.getDate("tgl_transaksi").toLocalDate();
        this.totalBayar = rs.getDouble("total_bayar");
        this.statusBayar = new StatusBayar(rs.getString("status_bayar"));
        this.pembayaran = Pembayaran.dariBaris(rs);
    }

    // ---------- Method sesuai class diagram ----------

    /** Menjalankan pembayaran (polimorfik). Bila berhasil, status menjadi MENUNGGU_VERIFIKASI. */
    public boolean prosesPembayaran() {
        if (pembayaran == null || !statusBayar.bolehKe(StatusBayar.MENUNGGU_VERIFIKASI) || !pembayaran.bayar()) {
            return false;
        }
        tglTransaksi = LocalDate.now();
        return statusBayar.ubahStatus(StatusBayar.MENUNGGU_VERIFIKASI);
    }

    /**
     * Keputusan admin: LUNAS (pesanan ikut menjadi DIPESAN) atau DITOLAK.
     * Kedua tabel diubah dalam satu transaksi database: berhasil semua atau batal semua.
     */
    public void verifikasi(boolean setuju) {
        String statusBaru = setuju ? StatusBayar.LUNAS : StatusBayar.DITOLAK;
        if (!statusBayar.bolehKe(statusBaru)) {
            throw new BisnisException("Transaksi dengan status \"" + statusBayar.tampilkanStatus() + "\" tidak dapat diverifikasi.");
        }
        Penyewaan sewa = setuju ? Penyewaan.ambil(idSewa) : null;

        try (Connection conn = Koneksi.buka()) {
            conn.setAutoCommit(false);
            try {
                if (!perbaruiStatus(conn, statusBaru)) {
                    throw new BisnisException("Transaksi ini sudah diverifikasi sebelumnya.");
                }
                if (setuju && !jadikanDipesan(conn, sewa)) {
                    throw new BisnisException("Pesanan #" + idSewa
                        + " tidak lagi menunggu pembayaran (mungkin sudah dibatalkan), jadi pembayarannya tidak bisa disetujui.");
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memverifikasi transaksi.", e);
        }
        statusBayar.ubahStatus(statusBaru);
    }

    /** Teks struk untuk struk.jsp. */
    public String buatStruk() {
        return String.join("\n",
            "RENTWEAR - STRUK TRANSAKSI",
            "--------------------------------",
            "No. transaksi : #" + idTransaksi,
            "No. pesanan   : #" + idSewa,
            "Tanggal       : " + tglTransaksi,
            "Pelanggan     : " + namaPelanggan,
            "Metode        : " + getMetodeBayar(),
            "Rincian       : " + (pembayaran == null ? "-" : pembayaran.getRincian()),
            "--------------------------------",
            "Total bayar   : Rp" + Tampilan.rupiah(totalBayar),
            "Status        : " + statusBayar.tampilkanStatus());
    }

    // ---------- Pembayaran ulang ----------

    /** Mengganti data pembayaran setelah transaksi ditolak, agar pelanggan bisa membayar lagi. */
    public void gantiPembayaran(Pembayaran baru) {
        if (!statusBayar.bolehKe(StatusBayar.MENUNGGU_VERIFIKASI)) {
            throw new BisnisException("Pesanan ini sudah dibayar. Status: " + statusBayar.tampilkanStatus() + ".");
        }
        this.pembayaran = baru;
    }

    // ---------- Database ----------

    /** Menyimpan hasil prosesPembayaran(): INSERT untuk transaksi baru, UPDATE untuk pembayaran ulang. */
    public void simpan() {
        if (!StatusBayar.MENUNGGU_VERIFIKASI.equals(statusBayar.getStatus())) {
            throw new BisnisException("Pembayaran belum diproses.");
        }
        try (Connection conn = Koneksi.buka()) {
            if (idTransaksi == 0) {
                tambah(conn);
            } else {
                perbaruiPembayaran(conn);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            // id_sewa UNIQUE: form terkirim dua kali
            throw new BisnisException("Pesanan ini sudah dibayar.");
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan transaksi.", e);
        }
    }

    private void tambah(Connection conn) throws SQLException {
        String sql = """
            INSERT INTO transaksi
                (id_sewa, tgl_transaksi, total_bayar, status_bayar,
                 metode, penyedia, no_telepon, nama_bank, no_rekening, bukti_transfer)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idSewa);
            ps.setDate(2, Date.valueOf(tglTransaksi));
            ps.setDouble(3, totalBayar);
            ps.setString(4, statusBayar.getStatus());
            pembayaran.isiKolom(ps, 5);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                idTransaksi = kunci.getInt(1);
            }
        }
    }

    private void perbaruiPembayaran(Connection conn) throws SQLException {
        String sql = """
            UPDATE transaksi
            SET tgl_transaksi = ?, status_bayar = ?,
                metode = ?, penyedia = ?, no_telepon = ?, nama_bank = ?, no_rekening = ?, bukti_transfer = ?
            WHERE id_transaksi = ? AND status_bayar IN ('BELUM_BAYAR', 'DITOLAK')
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tglTransaksi));
            ps.setString(2, statusBayar.getStatus());
            pembayaran.isiKolom(ps, 3);
            ps.setInt(9, idTransaksi);
            if (ps.executeUpdate() == 0) {
                throw new BisnisException("Pesanan ini sudah dibayar.");
            }
        }
    }

    /** Status lama ikut diperiksa di WHERE, sehingga false bila admin lain sudah lebih dulu memverifikasi. */
    private boolean perbaruiStatus(Connection conn, String statusBaru) throws SQLException {
        String sql = "UPDATE transaksi SET status_bayar = ? WHERE id_transaksi = ? AND status_bayar = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idTransaksi);
            ps.setString(3, statusBayar.getStatus());
            return ps.executeUpdate() == 1;
        }
    }

    /** Memakai aturan StatusSewa dan UPDATE milik Penyewaan, pada koneksi yang sama. */
    private static boolean jadikanDipesan(Connection conn, Penyewaan sewa) throws SQLException {
        return sewa != null
            && new StatusSewa(sewa.getStatus()).bolehKe(StatusSewa.DIPESAN)
            && sewa.perbaruiStatus(conn, StatusSewa.DIPESAN);
    }

    /** Satu transaksi, atau null bila tidak ada. */
    public static Transaksi ambil(int idTransaksi) {
        List<Transaksi> hasil = baca(PILIH + "WHERE t.id_transaksi = ?", idTransaksi);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Transaksi milik satu pesanan, atau null bila pesanan belum dibayar. */
    public static Transaksi untukSewa(int idSewa) {
        List<Transaksi> hasil = baca(PILIH + "WHERE t.id_sewa = ?", idSewa);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Semua transaksi untuk halaman admin; yang menunggu verifikasi di atas, lalu yang terbaru. */
    public static List<Transaksi> semua() {
        return baca(PILIH + "ORDER BY t.status_bayar = 'MENUNGGU_VERIFIKASI' DESC, t.id_transaksi DESC");
    }

    private static List<Transaksi> baca(String sql, int... parameter) {
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setInt(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Transaksi(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca data transaksi.", e);
        }
    }

    // ---------- Getter (status tidak bisa diubah langsung dari luar) ----------

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public int getIdSewa() {
        return idSewa;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public LocalDate getTglTransaksi() {
        return tglTransaksi;
    }

    public double getTotalBayar() {
        return totalBayar;
    }

    public String getStatus() {
        return statusBayar.getStatus();
    }

    public String tampilkanStatus() {
        return statusBayar.tampilkanStatus();
    }

    public boolean isLunas() {
        return statusBayar.isLunas();
    }

    public String getMetodeBayar() {
        return pembayaran == null ? "-" : pembayaran.getMetodeBayar();
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }
}
