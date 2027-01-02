
package rentwear.controller;

import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.util.TreeMap;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;

import rentwear.config.Tampilan;
import rentwear.config.Koneksi;
import rentwear.exception.BisnisException;
import rentwear.model.DataPengembalian;
import rentwear.model.Penyewaan;
import rentwear.model.StatusSewa;
import rentwear.model.Transaksi;
import rentwear.model.TransferBank;
import rentwear.model.Produk;
import rentwear.model.StokProduk;


/**
 * Semua halaman Admin dalam satu controller (semua rute diawali /admin, hanya untuk peran Admin).
 * Dikelompokkan per paket; tiap bagian punya PJ sendiri.
 */
@Controller
@RequestMapping("/admin")
public class AdminController extends BaseController {

    // ======================= Paket 5 Penyewaan (FR-14) =======================
    // PJ: Neila. Halaman: admin/dashboard.jsp (daftar pesanan + serahkan / catat pengembalian).
    //   GET  /admin                  daftar pesanan
    //   POST /admin/sewa/serahkan    parameter id
    //   POST /admin/sewa/kembali     parameter id, tglKembali, kondisi

    @GetMapping("")
    public String dashboard(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("daftar", SewaController.untukTampilan(Penyewaan.semua()));
        return tampil(req, "admin/dashboard");
    }

    @PostMapping("/sewa/serahkan")
    public String serahkanSewa(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        Penyewaan sewa = ambilSewa(req);
        if (sewa.ubahStatus(StatusSewa.SEDANG_DISEWA)) {
            pesan(req, "Pakaian untuk pesanan #" + sewa.getIdSewa() + " sudah diserahkan.");
        } else {
            galat(req, "Pesanan dengan status \"" + sewa.tampilkanStatus() + "\" belum bisa diserahkan.");
        }
        return alihkan("/admin");
    }

    @PostMapping("/sewa/kembali")
    public String catatKembali(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        Penyewaan sewa = ambilSewa(req);
        try {
            DataPengembalian data = new DataPengembalian(sewa);
            data.prosesPengembalian(SewaController.bacaTanggal(req, "tglKembali"), req.getParameter("kondisi"));
            data.simpan();
            pesan(req, "Pengembalian pesanan #" + sewa.getIdSewa() + " tercatat. Denda telat Rp"
                + Tampilan.rupiah(data.hitungDendaTelat()) + ", biaya kerusakan Rp"
                + Tampilan.rupiah(data.hitungBiayaKerusakan()) + ", total tagihan Rp"
                + Tampilan.rupiah(data.hitungTotalBiaya()) + ".");
        } catch (BisnisException e) {
            galat(req, e.getMessage());
        }
        return alihkan("/admin");
    }

    private static Penyewaan ambilSewa(HttpServletRequest req) {
        Penyewaan sewa = Penyewaan.ambil(id(req));
        if (sewa == null) {
            throw new BisnisException("Pesanan tidak ditemukan.");
        }
        return sewa;
    }

    // ======================= Paket 2 Produk (FR-03) =======================
    // Milla: CRUD produk dan stok awal yang disediakan pada form produk.
    private final rentwear.model.Katalog katalogProduk = new rentwear.model.Katalog();

    @GetMapping("/produk")
    public String daftarProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        List<Map<String, Object>> daftar = new java.util.ArrayList<>();
        for (rentwear.model.Produk p : katalogProduk.semuaProduk()) {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", p.getIdProduk()); m.put("jenis", p.getJenis()); m.put("nama", p.getNama());
            m.put("kategori", p.getKategori()); m.put("warna", p.getWarna());
            m.put("hargaDasar", p.getHargaDasar()); m.put("gambar", p.getGambar());
            m.put("stok", katalogProduk.ambilStok(p.getIdProduk()));
            if (p instanceof rentwear.model.Gaun x) { m.put("bahan",x.getBahan()); m.put("atribut",x.getModel()); }
            else if (p instanceof rentwear.model.Jas x) { m.put("bahan",x.getBahan()); m.put("atribut",x.getJenisJas()); m.put("biayaPembersihan",x.getBiayaPembersihan()); }
            else if (p instanceof rentwear.model.PakaianAdat x) { m.put("bahan",x.getBahan()); m.put("atribut",x.getAsalDaerah()); }
            else if (p instanceof rentwear.model.Aksesoris x) { m.put("atribut",x.getJenisAksesoris()); }
            daftar.add(m);
        }
        req.setAttribute("produk", daftar);
        return tampil(req, "admin/produk");
    }

    @PostMapping("/produk")
    public String simpanProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        try {
            String jenis = wajib(req, "jenis").toUpperCase(java.util.Locale.ROOT);
            String nama = wajib(req, "nama");
            String kategori = wajib(req, "kategori");
            String warna = wajib(req, "warna");
            double harga = angkaDesimal(req, "hargaDasar", true);
            String bahan = kosongKeNull(req.getParameter("bahan"));
            String atribut = kosongKeNull(req.getParameter("atribut"));
            double biaya = angkaDesimal(req, "biayaPembersihan", false);
            int id = req.getParameter("id") == null || req.getParameter("id").isBlank() ? 0 : Integer.parseInt(req.getParameter("id"));
            String gambar = gambarDefault(jenis);
            if (id > 0) {
                rentwear.model.Produk lama = katalogProduk.cariById(id);
                if (lama.getJenis().equals(jenis) && lama.getGambar() != null && !lama.getGambar().isBlank()) gambar = lama.getGambar();
            }
            if (harga <= 0) throw new rentwear.exception.BisnisException("Harga dasar harus lebih dari 0.");
            
            rentwear.model.Produk produk = switch (jenis) {
            case "GAUN" -> new rentwear.model.Gaun(
            id, nama, kategori, warna, harga,
            atribut, bahan, gambar
            );

            case "JAS" -> new rentwear.model.Jas(
            id, nama, kategori, warna, harga,
            atribut, bahan, biaya, gambar
            );

            case "ADAT" -> new rentwear.model.PakaianAdat(
            id, nama, kategori, warna, harga,
            atribut, bahan, gambar
            );

            case "AKSESORIS" -> new rentwear.model.Aksesoris(
            id, nama, kategori, warna, harga,
            atribut, gambar
            );

            default -> throw new rentwear.exception.BisnisException(
            "Jenis produk tidak valid."
            );
};

            Map<String,Integer> stok = new java.util.LinkedHashMap<>();
            stok.put("S", angkaBulat(req,"stokS")); stok.put("M", angkaBulat(req,"stokM"));
            stok.put("L", angkaBulat(req,"stokL")); stok.put("XL", angkaBulat(req,"stokXL"));
            stok.put("All", angkaBulat(req,"stokAll"));
            if (id == 0) katalogProduk.tambahProduk(produk, stok);
            else katalogProduk.ubahProduk(produk, stok);
            pesan(req, id == 0 ? "Produk berhasil ditambahkan." : "Produk berhasil diperbarui.");
        } catch (NumberFormatException e) {
            galat(req, "ID, harga, biaya, dan stok harus berupa angka yang valid.");
        } catch (rentwear.exception.BisnisException | IllegalArgumentException e) {
            galat(req, e.getMessage());
        }
        return alihkan("/admin/produk");
    }

    @PostMapping("/produk/hapus")
    public String hapusProduk(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        try {
            katalogProduk.hapusProduk(id(req));
            pesan(req, "Produk berhasil dihapus.");
        } catch (RuntimeException e) {
            galat(req, e.getMessage());
        }
        return alihkan("/admin/produk");
    }

    private static String wajib(HttpServletRequest req, String nama) {
        String nilai = req.getParameter(nama);
        if (nilai == null || nilai.isBlank()) throw new rentwear.exception.BisnisException("Kolom " + nama + " wajib diisi.");
        return nilai.trim();
    }
    private static String kosongKeNull(String nilai) { return nilai == null || nilai.isBlank() ? null : nilai.trim(); }
    private static double angkaDesimal(HttpServletRequest req, String nama, boolean wajib) {
        String v=req.getParameter(nama);
        if (v == null || v.isBlank()) { if (wajib) throw new rentwear.exception.BisnisException("Kolom " + nama + " wajib diisi."); return 0; }
        double n=Double.parseDouble(v); if (n < 0) throw new rentwear.exception.BisnisException(nama + " tidak boleh negatif."); return n;
    }
    private static int angkaBulat(HttpServletRequest req, String nama) {
        String v=req.getParameter(nama); if (v == null || v.isBlank()) return 0;
        int n=Integer.parseInt(v); if (n < 0) throw new rentwear.exception.BisnisException("Stok tidak boleh negatif."); return n;
    }
    private static String gambarDefault(String jenis) {
        return switch (jenis) {
            case "GAUN" -> "img/gaun-satin-navy.svg";
            case "JAS" -> "img/jas-hitam.svg";
            case "ADAT" -> "img/kebaya-jawa.svg";
            case "AKSESORIS" -> "img/clutch.svg";
            default -> "img/butik.png";
        };
    }
    
    // ======================= Paket 3 Ketersediaan (FR-07) =======================
    // Halaman: admin/kalender.jsp (stok per ukuran + kalender pemakaian).
    //   GET  /admin/kalender?id=1       halaman stok dan jadwal produk
    //   POST /admin/kalender/stok       ubah stok (parameter id, ukuran, aksi = tambah | kurangi | rusak, jumlah)
    // TODO: Admin.perbaruiStok / tandaiRusak -> StokProduk.tambahStok/kurangiStok/tandaiRusak (jaga tidak negatif);
    //       Admin.lihatKalender(produk) -> daftar JadwalSewa.
    // Mutiara: kalender penyewaan dan pengelolaan stok per ukuran.

    @GetMapping("/kalender")
    public String kalender(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");

        int idProduk = id(req);
        Produk produk = katalogProduk.cariById(idProduk);

        // Mengambil stok produk berdasarkan ukuran.
        List<Map<String, Object>> stok = new java.util.ArrayList<>();

        String sqlStok = "SELECT id_stok, ukuran, jumlah_total, jumlah_rusak "
                + "FROM stok_produk "
                + "WHERE id_produk = ? "
                + "ORDER BY FIELD(ukuran,'S','M','L','XL','All Size')";

        try (Connection conn = Koneksi.buka();
             PreparedStatement ps = conn.prepareStatement(sqlStok)) {

            ps.setInt(1, idProduk);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    StokProduk item = new StokProduk(
                            rs.getInt("id_stok"),
                            rs.getString("ukuran"),
                            rs.getInt("jumlah_total"),
                            rs.getInt("jumlah_rusak")
                    );

                    Map<String, Object> row = new java.util.LinkedHashMap<>();

                    row.put("ukuran", item.getUkuran());
                    row.put("tersedia", item.getJumlahTersedia());

                    stok.add(row);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal mengambil data stok produk.", e
            );
        }

        // Mengambil seluruh jadwal penyewaan produk.
        List<Map<String, Object>> jadwal = new java.util.ArrayList<>();

        String sqlJadwal = "SELECT ukuran, jumlah, tgl_mulai, tgl_selesai "
                + "FROM jadwal_sewa "
                + "WHERE id_produk = ? "
                + "ORDER BY tgl_mulai, ukuran";

        try (Connection conn = Koneksi.buka();
             PreparedStatement ps = conn.prepareStatement(sqlJadwal)) {

            ps.setInt(1, idProduk);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    Map<String, Object> row = new java.util.LinkedHashMap<>();

                    row.put("ukuran", rs.getString("ukuran"));
                    row.put("jumlah", rs.getInt("jumlah"));
                    row.put("mulai", rs.getDate("tgl_mulai").toLocalDate());
                    row.put("selesai", rs.getDate("tgl_selesai").toLocalDate());

                    jadwal.add(row);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal mengambil data jadwal penyewaan.", e
            );
        }

        // Mengirim data produk dan jadwal ke kalender.jsp.
        Map<String, Object> dataProduk = new java.util.LinkedHashMap<>();

        dataProduk.put("id", produk.getIdProduk());
        dataProduk.put("nama", produk.getNama());
        dataProduk.put("stok", stok);

        req.setAttribute("p", dataProduk);
        req.setAttribute("jadwal", jadwal);

        return tampil(req, "admin/kalender");
    }

    @PostMapping("/kalender/stok")
    public String ubahStok(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");

        String kembali = "/admin/kalender?id=" + req.getParameter("id");

        try {
            int idProduk = id(req);
            String ukuran = wajib(req, "ukuran");
            String aksi = wajib(req, "aksi")
                    .toLowerCase(java.util.Locale.ROOT);

            int jumlah = Integer.parseInt(wajib(req, "jumlah"));

            if (jumlah <= 0) {
                throw new BisnisException(
                        "Jumlah harus lebih dari 0."
                );
            }

            String sqlAmbil = "SELECT id_stok, ukuran, jumlah_total, jumlah_rusak "
                    + "FROM stok_produk "
                    + "WHERE id_produk = ? AND ukuran = ? "
                    + "FOR UPDATE";

            try (Connection conn = Koneksi.buka()) {

                conn.setAutoCommit(false);

                try {
                    StokProduk stok;

                    try (PreparedStatement ps = conn.prepareStatement(sqlAmbil)) {

                        ps.setInt(1, idProduk);
                        ps.setString(2, ukuran);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new BisnisException(
                                        "Stok untuk ukuran tersebut tidak ditemukan."
                                );
                            }

                            stok = new StokProduk(
                                    rs.getInt("id_stok"),
                                    rs.getString("ukuran"),
                                    rs.getInt("jumlah_total"),
                                    rs.getInt("jumlah_rusak")
                            );
                        }
                    }

                    // Menjalankan perubahan stok sesuai aksi admin.
                    switch (aksi) {

                        case "tambah" -> stok.tambahStok(jumlah);

                        case "kurangi" -> {
                            if (stok.getJumlahTersedia() - jumlah
                                    < maksimumReservasi(conn, idProduk, ukuran)) {

                                throw new BisnisException(
                                        "Stok tidak dapat dikurangi karena masih "
                                        + "dibutuhkan oleh jadwal penyewaan."
                                );
                            }

                            stok.kurangiStok(jumlah);
                        }

                        case "rusak" -> {
                            if (stok.getJumlahTersedia() - jumlah
                                    < maksimumReservasi(conn, idProduk, ukuran)) {

                                throw new BisnisException(
                                        "Stok tidak dapat ditandai rusak karena masih "
                                        + "dibutuhkan oleh jadwal penyewaan."
                                );
                            }

                            stok.tandaiRusak(jumlah);
                        }

                        default -> throw new BisnisException(
                                "Aksi stok tidak dikenal."
                        );
                    }

                    // Menyimpan perubahan stok ke database.
                    String sqlUpdate = "UPDATE stok_produk "
                            + "SET jumlah_total = ?, jumlah_rusak = ? "
                            + "WHERE id_stok = ?";

                    try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {

                        ps.setInt(1, stok.getJumlahTotal());
                        ps.setInt(2, stok.getJumlahRusak());
                        ps.setInt(3, stok.getIdStok());

                        ps.executeUpdate();
                    }

                    conn.commit();

                    pesan(req,
                            "Stok ukuran " + ukuran
                            + " berhasil diperbarui."
                    );

                } catch (SQLException | RuntimeException e) {

                    conn.rollback();
                    throw e;

                } finally {
                    conn.setAutoCommit(true);
                }
            }

        } catch (NumberFormatException e) {

            galat(req,
                    "ID dan jumlah harus berupa angka yang valid."
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Gagal memperbarui stok produk.", e
            );

        } catch (BisnisException | IllegalArgumentException e) {

            galat(req, e.getMessage());
        }

        return alihkan(kembali);
    }

    // Menghitung jumlah reservasi maksimum yang berlangsung bersamaan.
    // Digunakan agar stok tidak dikurangi sampai mengganggu penyewaan aktif.
    private static int maksimumReservasi(
            Connection conn,
            int idProduk,
            String ukuran) throws SQLException {

        String sql = "SELECT jumlah, tgl_mulai, tgl_selesai "
                + "FROM jadwal_sewa "
                + "WHERE id_produk = ? AND ukuran = ?";

        Map<LocalDate, Integer> perubahan = new TreeMap<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProduk);
            ps.setString(2, ukuran);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    LocalDate mulai = rs.getDate("tgl_mulai").toLocalDate();

                    LocalDate selesai = rs.getDate("tgl_selesai")
                            .toLocalDate()
                            .plusDays(1);

                    int jumlah = rs.getInt("jumlah");

                    perubahan.merge(
                            mulai, jumlah, Integer::sum
                    );

                    perubahan.merge(
                            selesai, -jumlah, Integer::sum
                    );
                }
            }
        }

        int sedangDipesan = 0;
        int maksimum = 0;

        for (int perubahanHari : perubahan.values()) {

            sedangDipesan += perubahanHari;

            maksimum = Math.max(
                    maksimum, sedangDipesan
            );
        }

        return maksimum;
    }


    // ======================= Paket 6 Pembayaran (FR-13) =======================
    // PJ: Tiara. Halaman: admin/transaksi.jsp
    //   GET  /admin/transaksi              daftar transaksi
    //   GET  /admin/transaksi/bukti        berkas bukti transfer (parameter id)
    //   POST /admin/transaksi/verifikasi   parameter id, setuju (true / false)

    @GetMapping("/transaksi")
    public String daftarTransaksi(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        req.setAttribute("daftar", Transaksi.semua().stream().map(PembayaranController::untukTampilan).toList());
        return tampil(req, "admin/transaksi");
    }

    @GetMapping("/transaksi/bukti")
    public ResponseEntity<Resource> buktiTransfer(HttpServletRequest req) {
        if (!cek(req, "Admin")) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        if (!(ambilTransaksi(req).getPembayaran() instanceof TransferBank transfer) || transfer.getBuktiTransfer() == null) {
            throw new BisnisException("Transaksi ini tidak memiliki bukti transfer.");
        }
        Resource berkas = new FileSystemResource(PembayaranController.FOLDER_BUKTI.resolve(transfer.getBuktiTransfer()));
        if (!berkas.exists()) {
            throw new BisnisException("Berkas bukti transfer tidak ditemukan di komputer ini.");
        }
        return ResponseEntity.ok()
            .contentType(MediaTypeFactory.getMediaType(berkas).orElse(MediaType.APPLICATION_OCTET_STREAM))
            .header("X-Content-Type-Options", "nosniff")
            .body(berkas);
    }

    @PostMapping("/transaksi/verifikasi")
    public String verifikasiTransaksi(HttpServletRequest req) {
        if (!cek(req, "Admin")) return alihkan("/login");
        String setuju = req.getParameter("setuju");
        if (!"true".equals(setuju) && !"false".equals(setuju)) {
            throw new BisnisException("Pilih setujui atau tolak.");
        }
        Transaksi t = ambilTransaksi(req);
        try {
            t.verifikasi("true".equals(setuju));
            pesan(req, "Transaksi #" + t.getIdTransaksi() + (t.isLunas()
                ? " disetujui. Pesanan #" + t.getIdSewa() + " sekarang berstatus Dipesan."
                : " ditolak. Pelanggan dapat mengirim ulang pembayaran."));
        } catch (BisnisException e) {
            galat(req, e.getMessage());
        }
        return alihkan("/admin/transaksi");
    }

    private static Transaksi ambilTransaksi(HttpServletRequest req) {
        Transaksi t = Transaksi.ambil(id(req));
        if (t == null) {
            throw new BisnisException("Transaksi tidak ditemukan.");
        }
        return t;
    }
}
