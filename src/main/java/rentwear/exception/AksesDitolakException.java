package rentwear.exception;

/** Belum login atau peran tidak berhak. HTTP 401/403. */
public class AksesDitolakException extends BisnisException {
    private final boolean belumLogin;

    public AksesDitolakException(String pesan, boolean belumLogin) {
        super(pesan);
        this.belumLogin = belumLogin;
    }

    public boolean isBelumLogin() {
        return belumLogin;
    }
}
