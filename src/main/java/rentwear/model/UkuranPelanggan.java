package rentwear.model;

/**
 * PJ     : 
 * Rancangan: class UkuranPelanggan
 *
 * ATRIBUT (sesuai class diagram):
 *   - tinggiBadan: double
 *   - lingkarDada: double
 *   - lingkarPinggang: double
 *   - lingkarPinggul: double   (semua PRIVATE, satuan cm)
 *
 * METHOD (signature jangan diubah tanpa persetujuan anggota terkait, proposal 3.4.1):
 *   + perbarui(tinggi, dada, pinggang, pinggul): void   -> WAJIB memanggil validasi() dulu
 *   - validasi(): boolean   -> PRIVATE, cek rentang wajar (mis. tinggi 120-220, dada 60-140)
 *   + getter publik
 *
 * CATATAN:
 *   - OOP: Encapsulation (validasi private, hanya dipanggil dari perbarui()).
 *   - Composition dengan Pelanggan (mis. @Embedded atau @OneToOne cascade ALL).
 *   - FR-08. Halaman: #/ukuran (form profil ukuran). Dipakai modul Ukuran & Katalog lewat PanduanUkuran.
 */
public class UkuranPelanggan {

    // TODO: tulis atribut, constructor, dan method di atas.
    // TODO: tambahkan getter/setter publik seperlunya; atribut tetap private/protected.
}
