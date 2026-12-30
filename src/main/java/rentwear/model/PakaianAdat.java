
package rentwear.model;

/**
 * PJ     : MillaShinta
 * Rancangan: class PakaianAdat extends Produk
 *
 * ATRIBUT:
 *   - asalDaerah: String
 *   - bahan: String
 */

public class PakaianAdat extends Produk {

    private String asalDaerah;
    private String bahan;

    public PakaianAdat(int id, String nama, String kategori,
                       String warna, double hargaDasar,
                       String asalDaerah, String bahan,
                       String gambar) {

        super(id, nama, kategori, warna, hargaDasar);
        this.asalDaerah = asalDaerah;
        this.bahan = bahan;

        this.jenis = "ADAT";
        this.gambar = gambar;
    }

    @Override
    public double hitungHargaSewa(int hari) {
        if (hari <= 0) {
            throw new IllegalArgumentException(
                "Lama sewa harus lebih dari 0 hari."
            );
        }

        double total = hargaDasar * hari;

        if (hari >= 3) {
            total = total * 0.9;
        }

        return total;
    }

    @Override
    public String ambilDetail() {
        return "Asal daerah: " + asalDaerah +
               ", Bahan: " + bahan;
    }

    @Override
    public PanduanUkuran getPanduanUkuran() {
        return new PanduanUkuranAdat();
    }

    public String getAsalDaerah() {
        return asalDaerah;
    }

    public String getBahan() {
        return bahan;
    }
}
