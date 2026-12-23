package id.ac.umk.sibengkel.model;

/** Pelanggan umum: tanpa diskon, maksimal 5 item, garansi 7 hari. */
public class Reguler extends Pelanggan {
    private String alamat;

    public Reguler() {
        super();
    }

    public Reguler(int id, String kode, String nama, String noHp, String noPolisi, String alamat) {
        super(id, kode, nama, noHp, noPolisi);
        setAlamat(alamat);
    }

    @Override
    public String getJenis() {
        return "REGULER";
    }

    @Override
    public long hitungDiskon(long totalBiaya) {
        return 0;
    }

    @Override
    public int getBatasItem() {
        return 5;
    }

    @Override
    public int getLamaGaransi() {
        return 7;
    }

    @Override
    public String getInfoKhusus() {
        return getAlamat();
    }

    @Override
    public void setInfoKhusus(String info) {
        setAlamat(info);
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = Validasi.wajib(alamat, "Alamat");
    }
}
