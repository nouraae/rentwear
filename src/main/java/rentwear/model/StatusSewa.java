package rentwear.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * PJ: Neila (FR-11)
 * Menyimpan status penyewaan dan menjaga agar perpindahannya berurutan:
 *   MENUNGGU_PEMBAYARAN -> DIPESAN -> SEDANG_DISEWA -> DIKEMBALIKAN
 *   DIBATALKAN hanya bisa dari MENUNGGU_PEMBAYARAN atau DIPESAN.
 */
public class StatusSewa {
    public static final String MENUNGGU_PEMBAYARAN = "MENUNGGU_PEMBAYARAN";
    public static final String DIPESAN = "DIPESAN";
    public static final String SEDANG_DISEWA = "SEDANG_DISEWA";
    public static final String DIKEMBALIKAN = "DIKEMBALIKAN";
    public static final String DIBATALKAN = "DIBATALKAN";

    // Status sekarang -> daftar status berikutnya yang diizinkan
    private static final Map<String, List<String>> ALUR = Map.of(
        MENUNGGU_PEMBAYARAN, List.of(DIPESAN, DIBATALKAN),
        DIPESAN, List.of(SEDANG_DISEWA, DIBATALKAN),
        SEDANG_DISEWA, List.of(DIKEMBALIKAN),
        DIKEMBALIKAN, List.of(),
        DIBATALKAN, List.of()
    );

    private String status;
    private LocalDate tglUbah;

    /** Status awal untuk pesanan baru. */
    public StatusSewa() {
        this(MENUNGGU_PEMBAYARAN);
    }

    /** Dipakai saat membaca status dari database. */
    public StatusSewa(String status) {
        if (status == null || !ALUR.containsKey(status)) {
            throw new IllegalArgumentException("Status sewa tidak dikenal: " + status);
        }
        this.status = status;
        this.tglUbah = LocalDate.now();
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
        tglUbah = LocalDate.now();
        return true;
    }

    /** Pesanan hanya dapat dibatalkan sebelum pakaian diserahkan. */
    public boolean isDapatDibatalkan() {
        return bolehKe(DIBATALKAN);
    }

    /** Label status untuk ditampilkan di halaman. */
    public String tampilkanStatus() {
        switch (status) {
            case MENUNGGU_PEMBAYARAN:
                return "Menunggu pembayaran";
            case DIPESAN:
                return "Dipesan";
            case SEDANG_DISEWA:
                return "Sedang disewa";
            case DIKEMBALIKAN:
                return "Dikembalikan";
            default:
                return "Dibatalkan";
        }
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getTglUbah() {
        return tglUbah;
    }
}
