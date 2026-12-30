package rentwear.model;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

/**
 * PJ: Tiara (FR-12)
 * Pembayaran lewat transfer bank. Sah bila bukti transfer sudah diunggah;
 * berkasnya disimpan PembayaranController, di sini hanya nama berkasnya.
 */
public class TransferBank extends Pembayaran {
    public static final String KODE = "TRANSFER";   // nilai kolom metode dan parameter form

    private final String namaBank;
    private final String noRekening;
    private String buktiTransfer;

    public TransferBank(double nominal, String namaBank, String noRekening) {
        super(nominal);
        this.namaBank = namaBank == null ? "" : namaBank.trim();
        this.noRekening = rapikanNomor(noRekening);
    }

    /** Mencatat nama berkas bukti transfer. */
    public void unggahBukti(String berkas) {
        this.buktiTransfer = berkas;
    }

    /** Berhasil bila bank dan nomor rekening terisi benar serta bukti transfer sudah ada. */
    @Override
    public boolean bayar() {
        return nominal > 0
            && !namaBank.isEmpty() && namaBank.length() <= 30
            && noRekening.matches("\\d{8,20}")
            && buktiTransfer != null && !buktiTransfer.isBlank();
    }

    @Override
    public String getMetodeBayar() {
        return "Transfer Bank";
    }

    @Override
    public String getRincian() {
        return namaBank + " " + noRekening;
    }

    @Override
    void isiKolom(PreparedStatement ps, int awal) throws SQLException {
        ps.setString(awal, KODE);
        ps.setNull(awal + 1, Types.VARCHAR);
        ps.setNull(awal + 2, Types.VARCHAR);
        ps.setString(awal + 3, namaBank);
        ps.setString(awal + 4, noRekening);
        ps.setString(awal + 5, buktiTransfer);
    }

    public String getNamaBank() {
        return namaBank;
    }

    public String getNoRekening() {
        return noRekening;
    }

    public String getBuktiTransfer() {
        return buktiTransfer;
    }
}
