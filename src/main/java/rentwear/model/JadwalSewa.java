
package rentwear.model;

import java.time.LocalDate;

public class JadwalSewa {

    private int idJadwal;
    private String ukuran;
    private int jumlah;
    private LocalDate tglMulai;
    private LocalDate tglSelesai;

    public JadwalSewa(
            int idJadwal,
            String ukuran,
            int jumlah,
            LocalDate tglMulai,
            LocalDate tglSelesai) {

        this.idJadwal = idJadwal;
        this.ukuran = ukuran;
        this.jumlah = jumlah;
        this.tglMulai = tglMulai;
        this.tglSelesai = tglSelesai;
    }

    public int getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(int idJadwal) {
        this.idJadwal = idJadwal;
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public LocalDate getTglMulai() {
        return tglMulai;
    }

    public void setTglMulai(LocalDate tglMulai) {
        this.tglMulai = tglMulai;
    }

    public LocalDate getTglSelesai() {
        return tglSelesai;
    }

    public void setTglSelesai(LocalDate tglSelesai) {
        this.tglSelesai = tglSelesai;
    }

    public boolean bentrok(
            LocalDate mulai,
            LocalDate selesai) {

        return !tglMulai.isAfter(selesai)
                && !tglSelesai.isBefore(mulai);
    }
}
