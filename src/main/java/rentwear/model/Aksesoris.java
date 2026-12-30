
package rentwear.model;

/**
 * PJ     : MillaShinta
 * Rancangan: class Aksesoris extends Produk
 *
 * ATRIBUT:
 *   - jenisAksesoris: String
 *
 * METHOD:
 *   + hitungHargaSewa(hari): double
 *   + ambilDetail(): String
 *   + getPanduanUkuran(): PanduanUkuran
 *   + isAllSize(): boolean
 */

public class Aksesoris extends Produk {

    private String jenisAksesoris;

    public Aksesoris(int id, String nama, String kategori,
                     String warna, double hargaDasar,
                     String jenisAksesoris, String gambar) {

        super(id, nama, kategori, warna, hargaDasar);
        this.jenisAksesoris = jenisAksesoris;

        this.jenis = "AKSESORIS";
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
        return "Jenis aksesoris: " + jenisAksesoris;
    }

    @Override
    public PanduanUkuran getPanduanUkuran() {
        return null;
    }

    @Override
    public boolean isAllSize() {
        return true;
    }

    public String getJenisAksesoris() {
        return jenisAksesoris;
    }
}
