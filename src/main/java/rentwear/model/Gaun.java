package rentwear.model;

/**
 * PJ     : MillaShinta
 * Rancangan: class Gaun extends Produk
 *
 * ATRIBUT (sesuai class diagram):
 *   - model: String
 *   - bahan: String
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + hitungHargaSewa(hari): double   -> hargaDasar x hari
 *   + ambilDetail(): String   -> info model & bahan gaun
 *   + getPanduanUkuran(): PanduanUkuran   -> new PanduanUkuranGaun()
 *
 * CATATAN:
 *   - FR-03, FR-04. Ukuran gaun memakai dada, pinggang, pinggul (modul Ukuran).
 */
public class Gaun extends Produk {

    private String model;
    private String bahan;

    public Gaun(int id, String nama, String kategori,
            String warna, double hargaDasar,
            String model, String bahan, String gambar) {

    super(id, nama, kategori, warna, hargaDasar);
    this.model = model;
    this.bahan = bahan;
    this.jenis = "GAUN";
    this.gambar = gambar;
    }

    @Override
    public double hitungHargaSewa(int hari) {
        if (hari <= 0) {
            throw new IllegalArgumentException(
                "Lama sewa harus lebih dari 0 hari."
            );
        }
        return hargaDasar * hari;
    }

    @Override
    public String ambilDetail() {
        return "Model: " + model + ", Bahan: " + bahan;
    }

    @Override
    public PanduanUkuran getPanduanUkuran() {
        return new PanduanUkuranGaun();
    }

    public String getModel() {
        return model;
    }

    public String getBahan() {
        return bahan;
    }
}
