package rentwear.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * PJ: Tiara (FR-12)
 * Induk semua metode pembayaran (Abstraction + Polymorphism). Transaksi cukup memanggil bayar()
 * tanpa peduli metodenya; tiap subkelas menentukan sendiri syarat pembayaran yang sah.
 */
public abstract class Pembayaran {
    protected int idPembayaran;   // sama dengan id_transaksi, karena pembayaran disimpan di tabel transaksi
    protected double nominal;

    protected Pembayaran(double nominal) {
        this.nominal = nominal;
    }

    /** Memproses pembayaran (simulasi). Mengembalikan false bila datanya belum lengkap atau tidak sah. */
    public abstract boolean bayar();

    public abstract String getMetodeBayar();

    /** Keterangan singkat untuk struk dan halaman verifikasi, mis. "GoPay 081234567890". */
    public abstract String getRincian();

    /** Mengisi 6 kolom metode, penyedia, no_telepon, nama_bank, no_rekening, bukti_transfer mulai dari posisi awal. */
    abstract void isiKolom(PreparedStatement ps, int awal) throws SQLException;

    /** Membentuk subkelas yang sesuai dari satu baris tabel transaksi, atau null bila belum ada metode. */
    static Pembayaran dariBaris(ResultSet rs) throws SQLException {
        String metode = rs.getString("metode");
        double nominal = rs.getDouble("total_bayar");
        Pembayaran hasil;
        if (DompetDigital.KODE.equals(metode)) {
            hasil = new DompetDigital(nominal, rs.getString("penyedia"), rs.getString("no_telepon"));
        } else if (TransferBank.KODE.equals(metode)) {
            TransferBank transfer = new TransferBank(nominal, rs.getString("nama_bank"), rs.getString("no_rekening"));
            transfer.unggahBukti(rs.getString("bukti_transfer"));
            hasil = transfer;
        } else {
            return null;
        }
        hasil.idPembayaran = rs.getInt("id_transaksi");
        return hasil;
    }

    /** Membuang spasi dan tanda hubung dari nomor; null menjadi teks kosong. */
    protected static String rapikanNomor(String nomor) {
        return nomor == null ? "" : nomor.replaceAll("[\\s-]", "");
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public double getNominal() {
        return nominal;
    }
}
