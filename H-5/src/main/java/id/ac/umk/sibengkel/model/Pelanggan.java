package id.ac.umk.sibengkel.model;

/** Superclass aktor. Aturan diskon, batas item, dan garansi ditentukan oleh subclass. */
public abstract class Pelanggan {
    private int id;
    private String kode;
    private String nama;
    private String noHp;
    private String noPolisi;

    protected Pelanggan() {
    }

    protected Pelanggan(int id, String kode, String nama, String noHp, String noPolisi) {
        this.id = id;
        setKode(kode);
        setNama(nama);
        setNoHp(noHp);
        setNoPolisi(noPolisi);
    }

    // ---- aturan bisnis, wajib di-override subclass ----
    public abstract String getJenis();

    /** Potongan harga (rupiah) dari total biaya servis. */
    public abstract long hitungDiskon(long totalBiaya);

    /** Banyaknya macam item yang boleh ada dalam satu servis. */
    public abstract int getBatasItem();

    /** Lama garansi servis dalam hari. */
    public abstract int getLamaGaransi();

    /** Data khas subclass: alamat (Reguler) atau nomor member (Member). */
    public abstract String getInfoKhusus();

    public abstract void setInfoKhusus(String info);

    // ---- getter / setter ----
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = Validasi.wajib(kode, "Kode pelanggan").toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajib(nama, "Nama pelanggan");
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        String nilai = Validasi.wajib(noHp, "No. HP");
        if (!nilai.matches("\\d{10,13}")) {
            throw new IllegalArgumentException("No. HP harus berupa 10-13 digit angka.");
        }
        this.noHp = nilai;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public void setNoPolisi(String noPolisi) {
        String nilai = Validasi.wajib(noPolisi, "No. polisi").toUpperCase();
        if (!nilai.matches("[A-Z]{1,2} \\d{1,4} [A-Z]{1,3}")) {
            throw new IllegalArgumentException("No. polisi harus berformat seperti: K 1234 AB");
        }
        this.noPolisi = nilai;
    }

    @Override
    public String toString() {
        return kode + " - " + nama + " (" + getJenis() + ")";
    }
}
