package rentwear.exception;

/** Data tidak ditemukan. HTTP 404. */
public class TidakDitemukanException extends BisnisException {
    public TidakDitemukanException(String pesan) {
        super(pesan);
    }
}
