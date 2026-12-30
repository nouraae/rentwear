package rentwear.model;

/**
 * PJ     : MillaShinta 
 * Rancangan: class Jas extends Produk
 *
 * ATRIBUT (sesuai class diagram):
 *   - jenisJas: String
 *   - bahan: String
 *   - biayaPembersihan: double
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + hitungHargaSewa(hari): double   -> (hargaDasar x hari) + biayaPembersihan
 *   + ambilDetail(): String
 *   + getPanduanUkuran(): PanduanUkuran   -> new PanduanUkuranJas()
 *
 * CATATAN:
 *   - Biaya pembersihan dikenakan SEKALI per unit, bukan per hari.
 */

package rentwear.model;

public class Jas extends Produk {

    private String jenisJas;
    private String bahan;
    private double biayaPembersihan;

    public Jas(int id, String nama, String kategori,
               String warna, double hargaDasar,
               String jenisJas, String bahan,
               double biayaPembersihan) {

        super(id, nama, kategori, warna, hargaDasar);
        this.jenisJas = jenisJas;
        this.bahan = bahan;
        this.biayaPembersihan = biayaPembersihan;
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
