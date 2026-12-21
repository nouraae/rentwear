package rentwear.dev;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DATA TIRUAN supaya halaman JSP terlihat sebelum backend selesai.
 * HAPUS pemakaian kelas ini di servlet milikmu begitu data asli (class model + JDBC) sudah ada.
 * Bentuk datanya sengaja mengikuti atribut class diagram. Saat Map diganti objek model,
 * di JSP ubah p.get("nama") menjadi p.getNama() (cast dari request.getAttribute).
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
            m("id", 1, "nama", "Gaun Brokat Merah", "kategori", "Gaun Pesta", "warna", "Merah", "hargaDasar", 150000.0, "gambar", "img/gaun-brokat-merah.svg", "jenis", "GAUN", "stok", stok(2, 3, 1, 1),
              "bahan", "Brokat", "atribut", "A-line", "spesifikasi", m("Model", "A-line", "Bahan", "Brokat")),
            m("id", 2, "nama", "Jas Hitam Slim Fit", "kategori", "Jas Formal", "warna", "Hitam", "hargaDasar", 120000.0, "gambar", "img/jas-hitam.svg", "jenis", "JAS", "stok", stok(0, 2, 2, 1),
              "bahan", "Wol", "atribut", "Slim fit", "biayaPembersihan", 30000.0, "spesifikasi", m("Jenis jas", "Slim fit", "Bahan", "Wol", "Biaya pembersihan", "Rp30.000")),
            m("id", 3, "nama", "Kebaya Jawa Hijau", "kategori", "Pakaian Adat", "warna", "Hijau", "hargaDasar", 130000.0, "gambar", "img/kebaya-jawa.svg", "jenis", "ADAT", "stok", stok(1, 2, 2, 0),
              "bahan", "Brokat", "atribut", "Jawa", "spesifikasi", m("Asal daerah", "Jawa", "Bahan", "Brokat", "Diskon", "10% bila sewa 3 hari atau lebih")),
            m("id", 4, "nama", "Tas Pesta Clutch", "kategori", "Aksesoris", "warna", "Hitam", "hargaDasar", 35000.0, "gambar", "img/clutch.svg", "jenis", "AKSESORIS",
              "stok", List.of(m("ukuran", "All Size", "tersedia", 5)), "atribut", "Clutch", "spesifikasi", m("Jenis", "Clutch", "Ukuran", "All size")));
    }

    public static Map<String, Object> produk(int id) {
        return produk().stream().filter(p -> ((Integer) p.get("id")) == id).findFirst().orElse(produk().get(0));
    }

    public static List<Map<String, Object>> riwayat() {
        return List.of(
            m("id", 101, "status", "SEDANG_DISEWA", "statusLabel", "Sedang disewa", "mulai", "2026-12-20", "selesai", "2026-12-24", "durasi", 5, "total", 750000.0,
              "items", List.of(m("nama", "Gaun Brokat Merah", "ukuran", "M", "jumlah", 1)),
              "dapatDibatalkan", false, "transaksi", m("id", 11, "metode", "Transfer Bank", "status", "LUNAS", "statusLabel", "Lunas")),
            m("id", 102, "status", "MENUNGGU_PEMBAYARAN", "statusLabel", "Menunggu pembayaran", "mulai", "2026-12-30", "selesai", "2026-12-31", "durasi", 2, "total", 270000.0,
              "items", List.of(m("nama", "Jas Hitam Slim Fit", "ukuran", "L", "jumlah", 1)),
              "dapatDibatalkan", true, "transaksi", null));
    }

    public static List<Map<String, Object>> transaksi() {
        return List.of(m("id", 11, "idSewa", 101, "pelanggan", "Sari", "metode", "Transfer Bank", "total", 750000.0, "status", "MENUNGGU_VERIFIKASI", "statusLabel", "Menunggu verifikasi"));
    }

}
