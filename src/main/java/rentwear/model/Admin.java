package rentwear.model;

public class Admin extends Pengguna {

    private String levelAdmin;

    public Admin() {
        super();
    }

    public Admin(int idPengguna, String nama, String email,
                 String kataSandi, String noTelepon,
                 String levelAdmin) {
        super(idPengguna, nama, email, kataSandi, noTelepon);
        this.levelAdmin = levelAdmin;
    }

    @Override
    public String getPeran() {
        return "Admin";
    }

    public String getLevelAdmin() {
        return levelAdmin;
    }

    public void setLevelAdmin(String levelAdmin) {
        this.levelAdmin = levelAdmin;
    }
}