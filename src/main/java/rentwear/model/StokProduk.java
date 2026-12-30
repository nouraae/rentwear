package rentwear.model;

public class StokProduk {
    private int idStok;
    private String ukuran;
    private int jumlahTotal;
    private int jumlahRusak;

    public StokProduk(int idStok, String ukuran, int jumlahTotal, int jumlahRusak) {
        if (ukuran == null || ukuran.isBlank()) {
            throw new IllegalArgumentException("Ukuran wajib diisi.");
        }
        if (jumlahTotal < 0 || jumlahRusak < 0 || jumlahRusak > jumlahTotal) {
            throw new IllegalArgumentException("Jumlah stok tidak valid.");
        }
        this.idStok = idStok;
        this.ukuran = ukuran.trim();
        this.jumlahTotal = jumlahTotal;
        this.jumlahRusak = jumlahRusak;
    }

    public int getIdStok() { return idStok; }
    public String getUkuran() { return ukuran; }
    public int getJumlahTotal() { return jumlahTotal; }
    public int getJumlahRusak() { return jumlahRusak; }

    public int getJumlahTersedia() { return jumlahTotal - jumlahRusak; }

    public void tambahStok(int jumlah) {
        validasiJumlah(jumlah);
        jumlahTotal = Math.addExact(jumlahTotal, jumlah);
    }

    public void kurangiStok(int jumlah) {
        validasiJumlah(jumlah);
        if (jumlah > getJumlahTersedia()) {
            throw new IllegalArgumentException("Pengurangan melebihi stok layak sewa.");
        }
        jumlahTotal -= jumlah;
    }

    public void tandaiRusak(int jumlah) {
        validasiJumlah(jumlah);
        if (jumlah > getJumlahTersedia()) {
            throw new IllegalArgumentException("Jumlah barang rusak melebihi stok layak sewa.");
        }
        jumlahRusak += jumlah;
    }

    private static void validasiJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
    }
}
