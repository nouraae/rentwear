package rentwear.model;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import rentwear.config.Koneksi;
import rentwear.exception.BisnisException;

/**
 * PJ: Neila (FR-10, FR-11)
 * Pesanan sewa milik pelanggan: daftar item, durasi, total biaya, dan status.
 *
 * Untuk paket lain:
 *   Transaksi.verifikasi()        -> Penyewaan.ambil(id).ubahStatus(StatusSewa.DIPESAN)  (langsung tersimpan)
 *   Pelanggan.lihatRiwayatSewa()  -> Penyewaan.riwayat(idPelanggan)
 *   Pelanggan.batalkanSewa(id)    -> Penyewaan.ambil(id).batalkan()
 */
public class Penyewaan {
    private static final String PILIH = """
        SELECT s.id_sewa, s.id_pelanggan, s.tgl_mulai, s.tgl_selesai, s.status, p.nama
        FROM penyewaan s
        JOIN pengguna p ON p.id_pengguna = s.id_pelanggan
        """;

    // Pemeriksaan stok dan reservasi dijalankan bergantian, agar dua pelanggan
    // yang memesan bersamaan tidak mendapat unit terakhir yang sama.
    private static final Object KUNCI_PESAN = new Object();

    private int idSewa;
    private int idPelanggan;
    private String namaPelanggan;
    private final LocalDate tglMulai;
    private final LocalDate tglSelesai;
    private final StatusSewa status;                            // composition 1 : 1
    private final List<ItemSewa> daftarItem = new ArrayList<>(); // composition 1 : 1..*
    private final ManajerKetersediaan manajer;

    /** Pesanan baru yang belum tersimpan di database. */
    public Penyewaan(LocalDate tglMulai, LocalDate tglSelesai) {
        this(tglMulai, tglSelesai, new ManajerKetersediaan());
    }

    Penyewaan(LocalDate tglMulai, LocalDate tglSelesai, ManajerKetersediaan manajer) {
        if (tglMulai == null || tglSelesai == null) {
            throw new BisnisException("Tanggal mulai dan selesai wajib diisi.");
        }
        if (tglMulai.isBefore(LocalDate.now())) {
            throw new BisnisException("Tanggal mulai tidak boleh sebelum hari ini.");
        }
        if (tglSelesai.isBefore(tglMulai)) {
            throw new BisnisException("Tanggal selesai tidak boleh sebelum tanggal mulai.");
        }
        this.tglMulai = tglMulai;
        this.tglSelesai = tglSelesai;
        this.status = new StatusSewa();
        this.manajer = manajer;
    }

    /** Pesanan yang dibaca dari database (tanggalnya boleh sudah lewat). */
    private Penyewaan(ResultSet rs) throws SQLException {
        this.idSewa = rs.getInt("id_sewa");
        this.idPelanggan = rs.getInt("id_pelanggan");
        this.namaPelanggan = rs.getString("nama");
        this.tglMulai = rs.getDate("tgl_mulai").toLocalDate();
        this.tglSelesai = rs.getDate("tgl_selesai").toLocalDate();
        this.status = new StatusSewa(rs.getString("status"));
        this.manajer = new ManajerKetersediaan();
    }

    // ---------- Method sesuai class diagram ----------

    /** Menambah item bila stoknya cukup pada tanggal sewa. Mengembalikan false bila tidak tersedia. */
    public boolean tambahItem(Produk produk, String ukuran, int jumlah) {
        ItemSewa item = new ItemSewa(produk, ukuran, jumlah);

        // Produk dan ukuran yang sama bisa sudah ada di pesanan ini, jadi jumlahnya ikut dihitung.
        if (!manajer.cekKetersediaan(produk, item.getUkuran(), tglMulai, tglSelesai,
                jumlah + jumlahDipesan(produk, item.getUkuran()))) {
            return false;
        }
        daftarItem.add(item);
        return true;
    }

    /** Lama sewa dalam hari. Hari mulai dan hari selesai ikut dihitung. */
    public int hitungDurasi() {
        return (int) ChronoUnit.DAYS.between(tglMulai, tglSelesai) + 1;
    }

    public double hitungTotal() {
        int hari = hitungDurasi();
        double total = 0;
        for (ItemSewa item : daftarItem) {
            total += item.hitungSubtotal(hari);
        }
        return total;
    }

    /** Mengubah status lewat StatusSewa. Pesanan yang sudah tersimpan ikut diperbarui di database. */
    public boolean ubahStatus(String statusBaru) {
        if (!status.bolehKe(statusBaru)) {
            return false;
        }
        if (idSewa > 0) {
            try (Connection conn = Koneksi.buka()) {
                if (!perbaruiStatus(conn, statusBaru)) {
                    return false;
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Gagal mengubah status penyewaan.", e);
            }
        }
        return status.ubahStatus(statusBaru);
    }

    /** Membatalkan pesanan sebelum disewa, lalu melepas jadwal agar stok kembali tersedia. */
    public boolean batalkan() {
        if (!status.isDapatDibatalkan() || !ubahStatus(StatusSewa.DIBATALKAN)) {
            return false;
        }
        lepaskanSemuaJadwal();
        return true;
    }

    // ---------- Database ----------

    /** Menyimpan pesanan beserta itemnya, lalu mereservasi jadwal setiap item. */
    public void simpan(int idPelanggan) {
        if (idSewa > 0) {
            throw new BisnisException("Pesanan ini sudah tersimpan.");
        }
        if (daftarItem.isEmpty()) {
            throw new BisnisException("Pesanan belum berisi pakaian.");
        }

        synchronized (KUNCI_PESAN) {
            for (ItemSewa item : daftarItem) {
                if (!manajer.cekKetersediaan(item.getProduk(), item.getUkuran(), tglMulai, tglSelesai,
                        jumlahDipesan(item.getProduk(), item.getUkuran()))) {
                    throw new BisnisException("Stok baru saja habis untuk tanggal tersebut. Pilih tanggal atau ukuran lain.");
                }
            }

            int idBaru = simpanPesanan(idPelanggan);
            try {
                for (ItemSewa item : daftarItem) {
                    item.setIdSewa(idBaru);
                    manajer.reservasi(item, tglMulai, tglSelesai);
                }
            } catch (RuntimeException e) {
                // Reservasi gagal: hapus pesanan (item dan jadwalnya ikut terhapus lewat ON DELETE CASCADE).
                hapusPesanan(idBaru);
                throw e;
            }
            this.idSewa = idBaru;
            this.idPelanggan = idPelanggan;
        }
    }

    /** Satu pesanan beserta itemnya, atau null bila tidak ada. */
    public static Penyewaan ambil(int idSewa) {
        List<Penyewaan> hasil = baca(PILIH + "WHERE s.id_sewa = ?", idSewa);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Riwayat sewa satu pelanggan, terbaru di atas. */
    public static List<Penyewaan> riwayat(int idPelanggan) {
        return baca(PILIH + "WHERE s.id_pelanggan = ? ORDER BY s.id_sewa DESC", idPelanggan);
    }

    /** Semua pesanan untuk halaman admin, terbaru di atas. */
    public static List<Penyewaan> semua() {
        return baca(PILIH + "ORDER BY s.id_sewa DESC");
    }

    private static List<Penyewaan> baca(String sql, int... parameter) {
        List<Penyewaan> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.buka()) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (int i = 0; i < parameter.length; i++) {
                    ps.setInt(i + 1, parameter[i]);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        hasil.add(new Penyewaan(rs));
                    }
                }
            }
            for (Penyewaan sewa : hasil) {
                sewa.bacaItem(conn);
            }
            return hasil;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca data penyewaan.", e);
        }
    }

    private void bacaItem(Connection conn) throws SQLException {
        Katalog katalog = new Katalog();
        String sql = """
            SELECT id_item, id_produk, ukuran, jumlah, harga_sewa_harian
            FROM item_sewa
            WHERE id_sewa = ?
            ORDER BY id_item
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSewa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftarItem.add(new ItemSewa(rs.getInt("id_item"), idSewa,
                        katalog.cariById(rs.getInt("id_produk")), rs.getString("ukuran"),
                        rs.getInt("jumlah"), rs.getDouble("harga_sewa_harian")));
                }
            }
        }
    }

    /** INSERT ke penyewaan dan item_sewa dalam satu transaksi: berhasil semua atau batal semua. */
    private int simpanPesanan(int idPelanggan) {
        String sqlSewa = "INSERT INTO penyewaan (id_pelanggan, tgl_mulai, tgl_selesai, status) VALUES (?, ?, ?, ?)";
        String sqlItem = "INSERT INTO item_sewa (id_sewa, id_produk, ukuran, jumlah, harga_sewa_harian) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Koneksi.buka()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psSewa = conn.prepareStatement(sqlSewa, Statement.RETURN_GENERATED_KEYS);
                PreparedStatement psItem = conn.prepareStatement(sqlItem)) {

                psSewa.setInt(1, idPelanggan);
                psSewa.setDate(2, Date.valueOf(tglMulai));
                psSewa.setDate(3, Date.valueOf(tglSelesai));
                psSewa.setString(4, status.getStatus());
                psSewa.executeUpdate();

                int idBaru;
                try (ResultSet kunci = psSewa.getGeneratedKeys()) {
                    kunci.next();
                    idBaru = kunci.getInt(1);
                }

                for (ItemSewa item : daftarItem) {
                    psItem.setInt(1, idBaru);
                    psItem.setInt(2, item.getProduk().getIdProduk());
                    psItem.setString(3, item.getUkuran());
                    psItem.setInt(4, item.getJumlah());
                    psItem.setDouble(5, item.getHargaSewaHarian());
                    psItem.executeUpdate();
                }
                conn.commit();
                return idBaru;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan pesanan. Pastikan Anda masuk dengan akun yang terdaftar.", e);
        }
    }

    private static void hapusPesanan(int idSewa) {
        try (Connection conn = Koneksi.buka();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM penyewaan WHERE id_sewa = ?")) {
            ps.setInt(1, idSewa);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membersihkan pesanan yang batal dibuat.", e);
        }
    }

    /**
     * UPDATE status memakai koneksi pemanggil. Status lama ikut diperiksa di WHERE, sehingga
     * hasilnya false bila status sudah lebih dulu diubah orang lain.
     */
    boolean perbaruiStatus(Connection conn, String statusBaru) throws SQLException {
        String sql = "UPDATE penyewaan SET status = ? WHERE id_sewa = ? AND status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idSewa);
            ps.setString(3, status.getStatus());
            return ps.executeUpdate() == 1;
        }
    }

    /** Dipanggil DataPengembalian setelah pengembalian tersimpan di database. */
    void selesaikan() {
        status.ubahStatus(StatusSewa.DIKEMBALIKAN);
        lepaskanSemuaJadwal();
    }

    private void lepaskanSemuaJadwal() {
        if (idSewa == 0) {
            return;   // pesanan belum tersimpan, jadi belum punya jadwal
        }
        for (ItemSewa item : daftarItem) {
            manajer.lepaskanJadwal(item);
        }
    }

    private int jumlahDipesan(Produk produk, String ukuran) {
        int jumlah = 0;
        for (ItemSewa item : daftarItem) {
            if (item.getProduk().getIdProduk() == produk.getIdProduk() && item.getUkuran().equals(ukuran)) {
                jumlah += item.getJumlah();
            }
        }
        return jumlah;
    }

    // ---------- Getter (status dan daftar item tidak bisa diubah langsung dari luar) ----------

    public int getIdSewa() {
        return idSewa;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public LocalDate getTglMulai() {
        return tglMulai;
    }

    public LocalDate getTglSelesai() {
        return tglSelesai;
    }

    public String getStatus() {
        return status.getStatus();
    }

    public String tampilkanStatus() {
        return status.tampilkanStatus();
    }

    public boolean isDapatDibatalkan() {
        return status.isDapatDibatalkan();
    }

    public List<ItemSewa> getDaftarItem() {
        return Collections.unmodifiableList(daftarItem);
    }
}
