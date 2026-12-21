package rentwear.dev;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DATA TIRUAN supaya halaman JSP terlihat sebelum backend selesai.
 * HAPUS pemakaian kelas ini di controller milikmu begitu data asli (service/repository) sudah ada.
 * Bentuk datanya sengaja mengikuti atribut class diagram, sehingga JSP tidak perlu diubah
 * saat Map diganti dengan objek model (EL ${p.nama} bekerja untuk Map maupun getter).
 */
public final class DataTiruan {
    private DataTiruan() { }

    private static Map<String, Object> m(Object... kv) {
        Map<String, Object> r = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) r.put((String) kv[i], kv[i + 1]);
        return r;
    }

    private static List<Map<String, Object>> stok(int s, int mm, int l, int xl) {
        return List.of(m("ukuran", "S", "tersedia", s), m("ukuran", "M", "tersedia", mm),
                m("ukuran", "L", "tersedia", l), m("ukuran", "XL", "tersedia", xl));
    }

    public static List<Map<String, Object>> produk() {
        return List.of(
            m("id", 1L, "nama", "Gaun Brokat Merah", "kategori", "Gaun Pesta", "warna", "Merah", "hargaDasar", 150000.0, "gambar", "img/gaun-brokat-merah.svg", "jenis", "GAUN", "stok", stok(2, 3, 1, 1),
              "spesifikasi", m("Model", "A-line", "Bahan", "Brokat")),
            m("id", 2L, "nama", "Jas Hitam Slim Fit", "kategori", "Jas Formal", "warna", "Hitam", "hargaDasar", 120000.0, "gambar", "img/jas-hitam.svg", "jenis", "JAS", "stok", stok(0, 2, 2, 1),
              "spesifikasi", m("Jenis jas", "Slim fit", "Bahan", "Wol", "Biaya pembersihan", "Rp30.000")),
            m("id", 3L, "nama", "Kebaya Jawa Hijau", "kategori", "Pakaian Adat", "warna", "Hijau", "hargaDasar", 130000.0, "gambar", "img/kebaya-jawa.svg", "jenis", "ADAT", "stok", stok(1, 2, 2, 0),
              "spesifikasi", m("Asal daerah", "Jawa", "Bahan", "Brokat", "Diskon", "10% bila sewa 3 hari atau lebih")),
            m("id", 4L, "nama", "Tas Pesta Clutch", "kategori", "Aksesoris", "warna", "Hitam", "hargaDasar", 35000.0, "gambar", "img/clutch.svg", "jenis", "AKSESORIS",
              "stok", List.of(m("ukuran", "All Size", "tersedia", 5)), "spesifikasi", m("Jenis", "Clutch", "Ukuran", "All size")));
    }

    public static Map<String, Object> produk(long id) {
        return produk().stream().filter(p -> ((Long) p.get("id")) == id).findFirst().orElse(produk().get(0));
    }

    public static List<Map<String, Object>> riwayat() {
        return List.of(
            m("id", 101L, "status", "SEDANG_DISEWA", "statusLabel", "Sedang disewa", "mulai", "2026-12-20", "selesai", "2026-12-24", "durasi", 5, "total", 750000.0,
              "items", List.of(m("nama", "Gaun Brokat Merah", "ukuran", "M", "jumlah", 1)),
              "dapatDibatalkan", false, "transaksi", m("id", 11L, "metode", "Transfer Bank", "status", "LUNAS", "statusLabel", "Lunas")),
            m("id", 102L, "status", "MENUNGGU_PEMBAYARAN", "statusLabel", "Menunggu pembayaran", "mulai", "2026-12-30", "selesai", "2026-12-31", "durasi", 2, "total", 270000.0,
              "items", List.of(m("nama", "Jas Hitam Slim Fit", "ukuran", "L", "jumlah", 1)),
              "dapatDibatalkan", true, "transaksi", null));
    }

    public static List<Map<String, Object>> transaksi() {
        return List.of(m("id", 11L, "idSewa", 101L, "pelanggan", "Sari", "metode", "Transfer Bank", "total", 750000.0, "status", "MENUNGGU_VERIFIKASI", "statusLabel", "Menunggu verifikasi"));
    }

}
