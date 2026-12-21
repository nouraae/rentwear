package rentwear.config;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Alat bantu kecil untuk JSP (JSP memakai scriptlet seperti modul, tanpa JSTL).
 *
 *   Tampilan.h(p.get("nama"))        -> teks aman (tanda < > & " diubah, mencegah XSS)
 *   Tampilan.rupiah(p.get("harga"))  -> 150000 menjadi 150.000
 *
 * Data tiruan berbentuk Map. Setelah class model jadi, JSP cukup memakai getter, mis. p.getNama().
 */
public final class Tampilan {
    private Tampilan() { }

    /** Mengubah teks agar aman ditampilkan di HTML. null menjadi teks kosong. */
    public static String h(Object o) {
        if (o == null) return "";
        return o.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** Angka ke format rupiah Indonesia tanpa "Rp" (titik sebagai pemisah ribuan). */
    public static String rupiah(Object o) {
        if (!(o instanceof Number)) return "0";
        return String.format(new Locale("id", "ID"), "%,.0f", ((Number) o).doubleValue());
    }

    /** Mengambil nilai angka (Integer/Long/Double) sebagai int. */
    public static int angka(Object o) {
        return o instanceof Number ? ((Number) o).intValue() : 0;
    }

    /** Menjadikan atribut request/Map sebagai daftar of Map (tanpa peringatan cast). */
    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> daftar(Object o) {
        return o == null ? List.of() : (List<Map<String, Object>>) o;
    }

    /** Menjadikan atribut request/Map sebagai Map. */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> peta(Object o) {
        return (Map<String, Object>) o;
    }
}
