package rentwear.exception;

/** Pelanggaran aturan bisnis (stok habis, status tidak valid, dsb). HTTP 400. */
public class BisnisException extends RuntimeException {
    public BisnisException(String pesan) {
        super(pesan);
    }
}
