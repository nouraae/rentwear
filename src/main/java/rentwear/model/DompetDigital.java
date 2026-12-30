package rentwear.model;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

/**
 * PJ: Tiara (FR-12)
 * Pembayaran lewat dompet digital. Berupa simulasi, tidak terhubung ke penyedia sungguhan.
 */
public class DompetDigital extends Pembayaran {
    public static final String KODE = "DOMPET";   // nilai kolom metode dan parameter form
    private static final List<String> DAFTAR_PENYEDIA = List.of("GoPay", "OVO", "DANA");

    private final String penyedia;
    private final String noTelepon;

    public DompetDigital(double nominal, String penyedia, String noTelepon) {
        super(nominal);
        this.penyedia = penyedia == null ? "" : penyedia.trim();
        this.noTelepon = rapikanNomor(noTelepon);
    }

    /** Berhasil bila penyedia dikenal dan nomor teleponnya nomor seluler Indonesia (08... atau +628...). */
    @Override
    public boolean bayar() {
        return nominal > 0
            && DAFTAR_PENYEDIA.contains(penyedia)
            && noTelepon.matches("(\\+62|62|0)8\\d{8,11}");
    }

    @Override
    public String getMetodeBayar() {
        return "Dompet Digital";
    }

    @Override
    public String getRincian() {
        return penyedia + " " + noTelepon;
    }

    @Override
    void isiKolom(PreparedStatement ps, int awal) throws SQLException {
        ps.setString(awal, KODE);
        ps.setString(awal + 1, penyedia);
        ps.setString(awal + 2, noTelepon);
        ps.setNull(awal + 3, Types.VARCHAR);
        ps.setNull(awal + 4, Types.VARCHAR);
        ps.setNull(awal + 5, Types.VARCHAR);
    }

    public String getPenyedia() {
        return penyedia;
    }

    public String getNoTelepon() {
        return noTelepon;
    }
}
