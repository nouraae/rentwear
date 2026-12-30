
package rentwear.model;

/**
 * PJ     : MillaShinta
 * Rancangan: class Jas extends Produk
 *
 * ATRIBUT:
 *   - jenisJas: String
 *   - bahan: String
 *   - biayaPembersihan: double
 *   - gambar: String (diwarisi dari Produk)
 *
 * METHOD:
 *   + hitungHargaSewa(hari): double
 *   + ambilDetail(): String
 *   + getPanduanUkuran(): PanduanUkuran
 *
 * CATATAN:
 *   - Biaya pembersihan dikenakan sekali per unit.
 */
public class Jas extends Produk {

    private String jenisJas;
    private String bahan;
    private double biayaPembersihan;

    public Jas(int id, String nama, String kategori,
               String warna, double hargaDasar,
               String jenisJas, String bahan,
               double biayaPembersihan, String gambar) {

        super(id, nama, kategori, warna, hargaDasar);

        this.jenisJas = jenisJas;
        this.bahan = bahan;
        this.biayaPembersihan = biayaPembersihan;
        this.jenis = "JAS";
        this.gambar = gambar;
    }

    @Override
    public double hitungHargaSewa(int hari) {
        if (hari <= 0) {
            throw new IllegalArgumentException(
                "Lama sewa harus lebih dari 0 hari."
            );
        }

        return (hargaDasar * hari) + biayaPembersihan;
    }

    @Override
    public String ambilDetail() {
        return "Jenis jas: " + jenisJas +
               ", Bahan: " + bahan;
    }

    @Override
    public PanduanUkuran getPanduanUkuran() {
        return new PanduanUkuranJas();
    }

    public double getBiayaPembersihan() {
        return biayaPembersihan;
    }

    public String getJenisJas() {
        return jenisJas;
    }

    public String getBahan() {
        return bahan;
    }
}
