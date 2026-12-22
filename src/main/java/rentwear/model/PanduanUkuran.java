package rentwear.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * PJ: Naura (FR-08, FR-09)
 *
 * Abstract class untuk menentukan rekomendasi dan
 * kesesuaian ukuran berdasarkan jenis pakaian.
 */
public abstract class PanduanUkuran {
    protected static final int DADA = 0;
    protected static final int PINGGANG = 1;
    protected static final int PINGGUL = 2;
    protected final Map<String, double[]> tabelUkuran = new LinkedHashMap<>();

    protected PanduanUkuran() {
        //                                    Dada      Pinggang    Pinggul
        tabelUkuran.put("S",  new double[]{80, 84,  62, 66,  86, 90});
        tabelUkuran.put("M",  new double[]{85, 88,  67, 70,  91, 94});
        tabelUkuran.put("L",  new double[]{89, 92,  71, 76,  95, 98});
        tabelUkuran.put("XL", new double[]{93, 98,  77, 82,  99, 104});
    }

    // Method abstrak yang diimplementasikan oleh subclass
    public abstract String tentukanUkuran(UkuranPelanggan u);
    public abstract double getToleransi();
    protected abstract int indeksIdeal(UkuranPelanggan u, double geser);

    // Membandingkan ukuran pilihan dengan ukuran ideal pelanggan
    public String bandingkanUkuran(UkuranPelanggan u, String ukuran) {
        int pilihan = indeksLabel(ukuran);
        if (pilihan < 0) {  // All Size atau ukuran yang tidak dikenali
            return "pas";
        }

        wajibAda(u);
        int terkecil = indeksIdeal(u, -getToleransi());
        int terbesar = indeksIdeal(u, getToleransi());

        if (pilihan < terkecil) {
            return "terlalu kecil";
        }
        if (pilihan > terbesar) {
            return "terlalu besar";
        }
        return "pas";
    }

    public boolean cocok(UkuranPelanggan u, String ukuran) {
        return "pas".equals(bandingkanUkuran(u, ukuran));
    }

    // Catatan jika ukuran badan di luar rentang tabel (null jika masih di dalam tabel)
    public String catatanDiLuarTabel(UkuranPelanggan u) {
        wajibAda(u);
        double[] kecil = tabelUkuran.get(label(0));
        double[] besar = tabelUkuran.get(label(indeksTerakhir()));

        if (u.getLingkarDada() < kecil[DADA * 2]
                || u.getLingkarPinggang() < kecil[PINGGANG * 2]
                || u.getLingkarPinggul() < kecil[PINGGUL * 2]) {
            return "Ukuran badan Anda di bawah rentang tabel ukuran, hasil rekomendasi hanya mendekati "
                + label(0) + ".";
        }
        if (u.getLingkarDada() > besar[DADA * 2 + 1]
                || u.getLingkarPinggang() > besar[PINGGANG * 2 + 1]
                || u.getLingkarPinggul() > besar[PINGGUL * 2 + 1]) {
            return "Ukuran badan Anda di atas rentang tabel ukuran, hasil rekomendasi hanya mendekati "
                + label(indeksTerakhir()) + ".";
        }
        return null;
    }

    // Menentukan panduan berdasarkan jenis pakaian
    public static PanduanUkuran untukJenis(String jenis) {
        if (jenis == null) {
            return null;
        }

        switch (jenis.trim().toUpperCase(Locale.ROOT)) {
            case "GAUN":
                return new PanduanUkuranGaun();

            case "JAS":
                return new PanduanUkuranJas();

            case "ADAT":
                return new PanduanUkuranAdat();

            default:
                return null;
        }
    }

    // Method pembantu untuk subclass
    protected int indeksUkuran(double nilai, int kolom) {
        int indeks = 0;

        for (double[] batas : tabelUkuran.values()) {
            double batasAtas = batas[kolom * 2 + 1];

            if (nilai <= batasAtas) {
                return indeks;
            }
            indeks++;
        }
        return indeksTerakhir();
    }

    protected String label(int indeks) {
        return new ArrayList<>(tabelUkuran.keySet()).get(indeks);
    }

    protected int indeksTerakhir() {
        return tabelUkuran.size() - 1;
    }

    private int indeksLabel(String ukuran) {
        if (ukuran == null) {
            return -1;
        }
        return new ArrayList<>(tabelUkuran.keySet()).indexOf(ukuran.trim().toUpperCase(Locale.ROOT));
    }

    protected static void wajibAda(UkuranPelanggan u) {
        if (u == null) {
            throw new IllegalArgumentException("Ukuran badan belum diisi.");
        }
    }
}