package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class PanduanUkuranGaun extends PanduanUkuran
 *
 * ATRIBUT (sesuai class diagram):
 *   - toleransi: double
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + tentukanUkuran(u): String   -> pakai dada, pinggang, pinggul; ambil label TERBESAR
 *
 * CATATAN:
 *   - Tabel konversi: Tabel 2.2 proposal.
 */
public class PanduanUkuranGaun extends PanduanUkuran {
    private final double toleransi;

    public PanduanUkuranGaun() {
        this(2.0);
    }

    public PanduanUkuranGaun(double toleransi) {
        this.toleransi = toleransi;
    }

    @Override
    public double getToleransi() {
        return toleransi;
    }

    @Override
    public String tentukanUkuran(UkuranPelanggan u) {
        wajibAda(u);
        return label(indeksIdeal(u, 0));
    }

    @Override
    protected int indeksIdeal(UkuranPelanggan u, double geser) {
        int indeksDada = indeksUkuran(u.getLingkarDada() + geser, DADA);
        int indeksPinggang = indeksUkuran(u.getLingkarPinggang() + geser, PINGGANG);
        int indeksPinggul = indeksUkuran(u.getLingkarPinggul() + geser, PINGGUL);
        return Math.max(indeksDada, Math.max(indeksPinggang, indeksPinggul));
    }
}