package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class PanduanUkuranJas extends PanduanUkuran
 *
 * ATRIBUT (sesuai class diagram):
 *   - toleransi: double
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + tentukanUkuran(u): String   -> pakai lingkar dada dan tinggi badan
 *
 * CATATAN:
 *   - Tinggi badan memengaruhi panjang lengan/jas.
 */
public class PanduanUkuranJas extends PanduanUkuran {
    // Asumsi batas tinggi badan untuk catatan panjang jas
    private static final double TINGGI_PENDEK = 160.0;
    private static final double TINGGI_JANGKUNG = 180.0;
    private final double toleransi;

    public PanduanUkuranJas() {
        this(2.0);
    }

    public PanduanUkuranJas(double toleransi) {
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
        return indeksUkuran(u.getLingkarDada() + geser, DADA);
    }

    // Catatan panjang jas berdasarkan tinggi badan (null jika tinggi normal)
    public String catatanTinggi(UkuranPelanggan u) {
        wajibAda(u);

        if (u.getTinggiBadan() >= TINGGI_JANGKUNG) {
            return "Anda tergolong tinggi, cek panjang badan dan lengan jas sebelum menyewa.";
        }
        if (u.getTinggiBadan() <= TINGGI_PENDEK) {
            return "Anda tergolong pendek, cek panjang badan dan lengan jas sebelum menyewa.";
        }
        return null;
    }
}