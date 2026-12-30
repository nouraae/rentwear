package rentwear.model;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import rentwear.config.Koneksi;
import rentwear.exception.BisnisException;

/**
 * PJ: Neila (FR-14)
 * Pencatatan pengembalian pakaian beserta denda dan biaya kerusakan.
 *
 * Rumus:
 *   denda telat     = jumlah hari telat x tarif harian semua item
 *   biaya kerusakan = BAIK 0%, RUSAK_RINGAN 25%, RUSAK_BERAT 100% dari total sewa
 *
 * Untuk Admin.catatPengembalian(d): setelah prosesPengembalian(), cukup panggil d.simpan().
 */
public class DataPengembalian {
    public static final String BAIK = "BAIK";
    public static final String RUSAK_RINGAN = "RUSAK_RINGAN";
    public static final String RUSAK_BERAT = "RUSAK_BERAT";

    private static final double PERSEN_RUSAK_RINGAN = 0.25;
    private static final double PERSEN_RUSAK_BERAT = 1.0;

    private int idPengembalian;
    private final Penyewaan sewa;          // association 1 : 1
    private final LocalDate batasKembali;
    private LocalDate tglKembali;
    private String kondisi = BAIK;
    private double biayaKerusakan;
    private final double dendaPerHari;

    /** Batas kembali dan tarif denda diambil dari pesanan. */
    public DataPengembalian(Penyewaan sewa) {
        this(sewa, sewa.getTglSelesai(), tarifHarian(sewa));
    }

    private DataPengembalian(Penyewaan sewa, LocalDate batasKembali, double dendaPerHari) {
        this.sewa = sewa;
        this.batasKembali = batasKembali;
        this.dendaPerHari = dendaPerHari;
    }

    private static double tarifHarian(Penyewaan sewa) {
        double tarif = 0;
        for (ItemSewa item : sewa.getDaftarItem()) {
            tarif += item.getHargaSewaHarian() * item.getJumlah();
        }
        return tarif;
    }

    // ---------- Method sesuai class diagram ----------

    /** Mengisi tanggal kembali dan kondisi pakaian, lalu menetapkan biaya kerusakannya. */
    public void prosesPengembalian(LocalDate tglKembali, String kondisi) {
        if (tglKembali == null) {
            throw new BisnisException("Tanggal kembali wajib diisi.");
        }
        if (tglKembali.isBefore(sewa.getTglMulai())) {
            throw new BisnisException("Tanggal kembali tidak boleh sebelum tanggal mulai sewa.");
        }
        double persen = persenKerusakan(kondisi);

        this.tglKembali = tglKembali;
        this.kondisi = kondisi;
        this.biayaKerusakan = persen * sewa.hitungTotal();
    }

    /** Kembali tepat pada batas waktu belum dihitung terlambat. */
    public boolean terlambat() {
        return tglKembali != null && tglKembali.isAfter(batasKembali);
    }

    public double hitungDendaTelat() {
        return hitungHariTelat() * dendaPerHari;
    }

    public double hitungBiayaKerusakan() {
        return biayaKerusakan;
    }

    public double hitungTotalBiaya() {
        return hitungDendaTelat() + hitungBiayaKerusakan();
    }

    public int hitungHariTelat() {
        return terlambat() ? (int) ChronoUnit.DAYS.between(batasKembali, tglKembali) : 0;
    }

    private static double persenKerusakan(String kondisi) {
        if (kondisi == null) {
            throw new BisnisException("Kondisi pakaian wajib dipilih.");
        }
        switch (kondisi) {
            case BAIK:
                return 0;
            case RUSAK_RINGAN:
                return PERSEN_RUSAK_RINGAN;
            case RUSAK_BERAT:
                return PERSEN_RUSAK_BERAT;
            default:
                throw new BisnisException("Kondisi pakaian tidak dikenal.");
        }
    }

    public String tampilkanKondisi() {
        switch (kondisi) {
            case RUSAK_RINGAN:
                return "Rusak ringan";
            case RUSAK_BERAT:
                return "Rusak berat";
            default:
                return "Baik";
        }
    }

    // ---------- Database ----------

    /**
     * Menyimpan pengembalian dan mengubah status sewa menjadi DIKEMBALIKAN dalam satu transaksi,
     * lalu melepas jadwal agar stok kembali tersedia.
     */
    public void simpan() {
        if (tglKembali == null) {
            throw new BisnisException("Pengembalian belum diproses.");
        }
        String sql = """
            INSERT INTO data_pengembalian
                (id_sewa, batas_kembali, tgl_kembali, kondisi, biaya_kerusakan, denda_per_hari)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = Koneksi.buka()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (!StatusSewa.SEDANG_DISEWA.equals(sewa.getStatus())
                        || !sewa.perbaruiStatus(conn, StatusSewa.DIKEMBALIKAN)) {
                    throw new BisnisException("Hanya pesanan yang sedang disewa yang bisa dikembalikan.");
                }
                ps.setInt(1, sewa.getIdSewa());
                ps.setDate(2, Date.valueOf(batasKembali));
                ps.setDate(3, Date.valueOf(tglKembali));
                ps.setString(4, kondisi);
                ps.setDouble(5, biayaKerusakan);
                ps.setDouble(6, dendaPerHari);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan data pengembalian.", e);
        }
        sewa.selesaikan();
    }

    /** Data pengembalian satu pesanan, atau null bila pakaian belum dikembalikan. */
    public static DataPengembalian ambil(Penyewaan sewa) {
        String sql = """
            SELECT id_pengembalian, batas_kembali, tgl_kembali, kondisi, biaya_kerusakan, denda_per_hari
            FROM data_pengembalian
            WHERE id_sewa = ?
            """;

        try (Connection conn = Koneksi.buka();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, sewa.getIdSewa());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                DataPengembalian data = new DataPengembalian(sewa,
                    rs.getDate("batas_kembali").toLocalDate(), rs.getDouble("denda_per_hari"));
                data.idPengembalian = rs.getInt("id_pengembalian");
                data.tglKembali = rs.getDate("tgl_kembali").toLocalDate();
                data.kondisi = rs.getString("kondisi");
                data.biayaKerusakan = rs.getDouble("biaya_kerusakan");
                return data;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca data pengembalian.", e);
        }
    }

    // ---------- Getter ----------

    public int getIdPengembalian() {
        return idPengembalian;
    }

    public LocalDate getBatasKembali() {
        return batasKembali;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public String getKondisi() {
        return kondisi;
    }

    public double getDendaPerHari() {
        return dendaPerHari;
    }
}
