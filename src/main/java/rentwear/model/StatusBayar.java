package rentwear.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * PJ: Tiara (FR-12, FR-13)
 * Menyimpan status pembayaran dan menjaga agar perpindahannya berurutan:
 *   BELUM_BAYAR -> MENUNGGU_VERIFIKASI -> LUNAS / DITOLAK
 *   DITOLAK -> MENUNGGU_VERIFIKASI (pelanggan mengirim ulang pembayaran).
 */
public class StatusBayar {
    public static final String BELUM_BAYAR = "BELUM_BAYAR";
    public static final String MENUNGGU_VERIFIKASI = "MENUNGGU_VERIFIKASI";
    public static final String LUNAS = "LUNAS";
    public static final String DITOLAK = "DITOLAK";

    // Status sekarang -> daftar status berikutnya yang diizinkan
    private static final Map<String, List<String>> ALUR = Map.of(
        BELUM_BAYAR, List.of(MENUNGGU_VERIFIKASI),
        MENUNGGU_VERIFIKASI, List.of(LUNAS, DITOLAK),
        DITOLAK, List.of(MENUNGGU_VERIFIKASI),
        LUNAS, List.of()
    );

    private String status;
    private LocalDate tglVerifikasi;   // null selama belum diverifikasi; tidak punya kolom di tabel transaksi

    /** Status awal untuk transaksi baru. */
    public StatusBayar() {
        this(BELUM_BAYAR);
    }

    /** Dipakai saat membaca status dari database. */
    public StatusBayar(String status) {
        if (status == null || !ALUR.containsKey(status)) {
            throw new IllegalArgumentException("Status bayar tidak dikenal: " + status);
        }
        this.status = status;
    }

    /** Memeriksa apakah perpindahan status diizinkan, tanpa mengubah status. */
    public boolean bolehKe(String statusBaru) {
        return statusBaru != null && ALUR.get(status).contains(statusBaru);
    }

    /** Mengubah status. Mengembalikan false bila urutannya tidak valid. */
    public boolean ubahStatus(String statusBaru) {
        if (!bolehKe(statusBaru)) {
            return false;
        }
        status = statusBaru;
        tglVerifikasi = MENUNGGU_VERIFIKASI.equals(statusBaru) ? null : LocalDate.now();
        return true;
    }

    public boolean isLunas() {
        return LUNAS.equals(status);
    }

    /** Label status untuk ditampilkan di halaman. */
    public String tampilkanStatus() {
        switch (status) {
            case BELUM_BAYAR:
                return "Belum bayar";
            case MENUNGGU_VERIFIKASI:
                return "Menunggu verifikasi";
            case LUNAS:
                return "Lunas";
            default:
                return "Ditolak";
        }
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getTglVerifikasi() {
        return tglVerifikasi;
    }
}
