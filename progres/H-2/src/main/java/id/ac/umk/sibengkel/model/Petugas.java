package id.ac.umk.sibengkel.model;

/** Petugas bengkel yang login dan mencatat servis. */
public class Petugas {
    private int id;
    private String username;
    private String password;
    private String nama;

    public Petugas() {
    }

    public Petugas(int id, String username, String password, String nama) {
        this.id = id;
        setUsername(username);
        this.password = password;
        setNama(nama);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = Validasi.wajib(username, "Username");
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = Validasi.wajib(password, "Password");
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajib(nama, "Nama petugas");
    }
}
