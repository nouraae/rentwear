package rentwear.model;

/**
 * PJ     : MillaShinta
 * Rancangan: class Katalog (aggregation dengan Produk 1 : 0..*)
 *
 * ATRIBUT (sesuai class diagram):
 *   - daftarProduk: List<Produk>
 *
 * METHOD:
 *   + tambahProduk(produk: Produk): void
 *   + hapusProduk(idProduk: int): void
 *   + cariProduk(kataKunci: String): List<Produk>
 *   + filterProduk(kategori: String, ukuran: String, hargaMaks: double): List<Produk>
 *   + urutkanHarga(naik: boolean): List<Produk>
 *   + filterSesuaiUkuran(u: UkuranPelanggan): List<Produk>
 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import rentwear.config.Koneksi;
import rentwear.exception.BisnisException;

/** Akses data katalog dan operasi CRUD produk melalui JDBC. */
public class Katalog {

    public Katalog() {
    }

    /** Mengambil seluruh produk. */
    public List<Produk> semuaProduk() {
        return queryProduk(
            "SELECT * FROM produk ORDER BY id_produk DESC",
            List.of()
        );
    }

    /** Mencari nama, kategori, atau warna. */
    public List<Produk> cariProduk(String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank()) {
            return semuaProduk();
        }

        String k = "%" + kataKunci.trim() + "%";

        return queryProduk(
            "SELECT * FROM produk WHERE nama LIKE ? OR kategori LIKE ? OR warna LIKE ? ORDER BY id_produk DESC",
            List.of(k, k, k)
        );
    }

    /** Filter jenis/kategori, ukuran, dan harga maksimum. */
    public List<Produk> filterProduk(
            String kategori,
            String ukuran,
            double hargaMaks) {

        StringBuilder sql = new StringBuilder(
            "SELECT p.* FROM produk p WHERE 1=1"
        );

        List<Object> args = new ArrayList<>();

        if (kategori != null && !kategori.isBlank()) {
            sql.append(" AND p.jenis = ?");
            args.add(kategori.trim().toUpperCase(Locale.ROOT));
        }

        if (hargaMaks > 0) {
            sql.append(" AND p.harga_dasar <= ?");
            args.add(hargaMaks);
        }

        if (ukuran != null && !ukuran.isBlank()) {
            sql.append(
                " AND EXISTS (SELECT 1 FROM stok_produk s " +
                "WHERE s.id_produk=p.id_produk AND s.ukuran=? " +
                "AND s.jumlah_total-s.jumlah_rusak>0)"
            );
            args.add(ukuran.trim());
        }

        sql.append(" ORDER BY p.id_produk DESC");

        return queryProduk(sql.toString(), args);
    }

    /** Mengurutkan harga dasar dari rendah atau tinggi. */
    public List<Produk> urutkanHarga(boolean naik) {
        return queryProduk(
            "SELECT * FROM produk ORDER BY harga_dasar " +
            (naik ? "ASC" : "DESC") +
            ", id_produk DESC",
            List.of()
        );
    }

    /** Filter produk berdasarkan ukuran badan pelanggan. */
    public List<Produk> filterSesuaiUkuran(UkuranPelanggan u) {

        if (u == null) {
            throw new BisnisException(
                "Isi ukuran badan terlebih dahulu untuk memakai filter ini."
            );
        }

        List<Produk> hasil = new ArrayList<>();

        for (Produk p : semuaProduk()) {

            if (p.isAllSize()) {
                if (ukuranTersedia(p.getIdProduk()).contains("All Size")) {
                    hasil.add(p);
                }
                continue;
            }

            PanduanUkuran panduan = p.getPanduanUkuran();

            if (panduan == null) {
                continue;
            }

            for (String ukuran : ukuranTersedia(p.getIdProduk())) {
                if (panduan.cocok(u, ukuran)) {
                    hasil.add(p);
                    break;
                }
            }
        }

        return hasil;
    }

    /** Mencari produk berdasarkan ID. */
    public Produk cariById(int id) {

        List<Produk> hasil = queryProduk(
            "SELECT * FROM produk WHERE id_produk = ?",
            List.of(id)
        );

        if (hasil.isEmpty()) {
            throw new BisnisException("Produk tidak ditemukan.");
        }

        return hasil.get(0);
    }

    /**
     * Menambah produk dan stok awal dalam satu transaksi.
     * Mengembalikan ID produk yang baru dibuat.
     */
    public int tambahProduk(Produk produk, Map<String, Integer> stok) {

        String sql = "INSERT INTO produk " +
            "(jenis,nama,kategori,warna,harga_dasar,gambar,bahan,atribut,biaya_pembersihan) " +
            "VALUES (?,?,?,?,?,?,?,?,?)";

        try (Connection c = Koneksi.buka()) {

            c.setAutoCommit(false);

            try (PreparedStatement ps = c.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                isiProduk(ps, produk);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new SQLException(
                            "ID produk baru tidak ditemukan."
                        );
                    }

                    int id = keys.getInt(1);

                    simpanStok(c, id, stok);

                    c.commit();

                    return id;
                }

            } catch (Exception e) {

                c.rollback();

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new IllegalStateException(
                    "Gagal menambahkan produk.", e
                );
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Gagal terhubung ke database saat menambah produk.", e
            );
        }
    }

    /** Signature rancangan: tambah produk tanpa stok awal. */
    public void tambahProduk(Produk produk) {
        tambahProduk(produk, Map.of());
    }

    /** Mengubah produk dan jumlah stok. */
    public void ubahProduk(Produk produk, Map<String, Integer> stok) {

        String sql = "UPDATE produk SET " +
            "jenis=?,nama=?,kategori=?,warna=?,harga_dasar=?,gambar=?," +
            "bahan=?,atribut=?,biaya_pembersihan=? WHERE id_produk=?";

        try (Connection c = Koneksi.buka()) {

            c.setAutoCommit(false);

            try {

                try (PreparedStatement ps = c.prepareStatement(sql)) {

                    isiProduk(ps, produk);
                    ps.setInt(10, produk.getIdProduk());

                    if (ps.executeUpdate() == 0) {
                        throw new BisnisException(
                            "Produk yang akan diubah tidak ditemukan."
                        );
                    }
                }

                simpanStok(c, produk.getIdProduk(), stok);

                c.commit();

            } catch (Exception e) {

                c.rollback();

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new IllegalStateException(
                    "Gagal mengubah produk.", e
                );
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Gagal terhubung ke database saat mengubah produk.", e
            );
        }
    }

    /** Menghapus produk berdasarkan ID. */
    public void hapusProduk(int idProduk) {

        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM produk WHERE id_produk=?")) {

            ps.setInt(1, idProduk);

            if (ps.executeUpdate() == 0) {
                throw new BisnisException("Produk tidak ditemukan.");
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Produk tidak dapat dihapus. Pastikan produk belum dipakai dalam transaksi penyewaan.",
                e
            );
        }
    }

    /** Mengambil data stok untuk JSP. */
    public List<Map<String, Object>> ambilStok(int idProduk) {

        String sql = "SELECT s.ukuran, " +
            "s.jumlah_total-s.jumlah_rusak AS tersedia " +
            "FROM stok_produk s JOIN produk p " +
            "ON p.id_produk=s.id_produk " +
            "WHERE s.id_produk=? " +
            "AND ((p.jenis='AKSESORIS' AND s.ukuran='All Size') " +
            "OR (p.jenis<>'AKSESORIS' AND s.ukuran<>'All Size')) " +
            "ORDER BY FIELD(s.ukuran,'S','M','L','XL','All Size')";

        List<Map<String, Object>> hasil = new ArrayList<>();

        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idProduk);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> row = new LinkedHashMap<>();

                    row.put("ukuran", rs.getString("ukuran"));
                    row.put("tersedia", rs.getInt("tersedia"));

                    hasil.add(row);
                }
            }

            return hasil;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Gagal membaca stok produk.", e
            );
        }
    }

    /** Mengambil daftar ukuran yang masih tersedia. */
    private List<String> ukuranTersedia(int idProduk) {

        List<String> hasil = new ArrayList<>();

        for (Map<String, Object> row : ambilStok(idProduk)) {

            if (((Number) row.get("tersedia")).intValue() > 0) {
                hasil.add(row.get("ukuran").toString());
            }
        }

        return hasil;
    }

    /** Menjalankan query produk. */
    private List<Produk> queryProduk(String sql, List<?> args) {

        List<Produk> hasil = new ArrayList<>();

        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 0; i < args.size(); i++) {
                ps.setObject(i + 1, args.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
            }

            return hasil;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Gagal membaca katalog produk.", e
            );
        }
    }

    /** Mengubah baris database menjadi objek Produk. */
    private Produk dariBaris(ResultSet rs) throws SQLException {

        int id = rs.getInt("id_produk");
        String jenis = rs.getString("jenis");
        String nama = rs.getString("nama");
        String kategori = rs.getString("kategori");
        String warna = rs.getString("warna");
        double harga = rs.getDouble("harga_dasar");
        String gambar = rs.getString("gambar");
        String bahan = rs.getString("bahan");
        String atribut = rs.getString("atribut");

        double biaya = rs.getDouble("biaya_pembersihan");

        if (rs.wasNull()) {
            biaya = 0;
        }

        return switch (jenis.toUpperCase(Locale.ROOT)) {

            case "GAUN" ->
                new Gaun(
                    id, nama, kategori, warna, harga,
                    atribut, bahan, gambar
                );

            case "JAS" ->
                new Jas(
                    id, nama, kategori, warna, harga,
                    atribut, bahan, biaya, gambar
                );

            case "ADAT" ->
                new PakaianAdat(
                    id, nama, kategori, warna, harga,
                    atribut, bahan, gambar
                );

            case "AKSESORIS" ->
                new Aksesoris(
                    id, nama, kategori, warna, harga,
                    atribut, gambar
                );

            default ->
                throw new SQLException(
                    "Jenis produk tidak dikenal: " + jenis
                );
        };
    }

    /** Mengisi parameter produk ke PreparedStatement. */
    private void isiProduk(PreparedStatement ps, Produk p)
            throws SQLException {

        ps.setString(1, p.getJenis());
        ps.setString(2, p.getNama());
        ps.setString(3, p.getKategori());
        ps.setString(4, p.getWarna());
        ps.setDouble(5, p.getHargaDasar());
        ps.setString(6, p.getGambar());

        String bahan = null;
        String atribut = null;
        double biaya = 0;

        if (p instanceof Gaun x) {
            bahan = x.getBahan();
            atribut = x.getModel();

        } else if (p instanceof Jas x) {
            bahan = x.getBahan();
            atribut = x.getJenisJas();
            biaya = x.getBiayaPembersihan();

        } else if (p instanceof PakaianAdat x) {
            bahan = x.getBahan();
            atribut = x.getAsalDaerah();

        } else if (p instanceof Aksesoris x) {
            atribut = x.getJenisAksesoris();
        }

        ps.setString(7, bahan);
        ps.setString(8, atribut);

        if (p instanceof Jas) {
            ps.setDouble(9, biaya);
        } else {
            ps.setNull(9, java.sql.Types.DECIMAL);
        }
    }

    /** Menyimpan atau memperbarui stok produk. */
    private void simpanStok(
            Connection c,
            int idProduk,
            Map<String, Integer> stok) throws SQLException {

        Map<String, Integer> data =
            stok == null ? Map.of() : stok;

        String[] ukuran = {
            "S", "M", "L", "XL", "All Size"
        };

        String cek = "SELECT jumlah_rusak FROM stok_produk " +
            "WHERE id_produk=? AND ukuran=? FOR UPDATE";

        String upsert = "INSERT INTO stok_produk " +
            "(id_produk,ukuran,jumlah_total,jumlah_rusak) " +
            "VALUES (?,?,?,0) " +
            "ON DUPLICATE KEY UPDATE jumlah_total=VALUES(jumlah_total)";

        for (String u : ukuran) {

            if (u.equals("All Size") && !data.containsKey("All")) {
                continue;
            }

            if (!u.equals("All Size") && data.containsKey("All")) {
                continue;
            }

            int total = Math.max(
                0,
                data.getOrDefault(
                    u.equals("All Size") ? "All" : u, 0
                )
            );

            try (PreparedStatement ps = c.prepareStatement(cek)) {

                ps.setInt(1, idProduk);
                ps.setString(2, u);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() &&
                        total < rs.getInt("jumlah_rusak")) {

                        throw new BisnisException(
                            "Stok " + u +
                            " tidak boleh lebih kecil dari jumlah barang rusak."
                        );
                    }
                }
            }

            try (PreparedStatement ps = c.prepareStatement(upsert)) {

                ps.setInt(1, idProduk);
                ps.setString(2, u);
                ps.setInt(3, total);

                ps.executeUpdate();
            }
        }
    }
}