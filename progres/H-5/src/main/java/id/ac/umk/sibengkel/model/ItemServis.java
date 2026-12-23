package id.ac.umk.sibengkel.model;

/** Superclass objek yang ditagihkan dalam servis: jasa atau sparepart. */
public abstract class ItemServis {
    private int id;
    private String kode;
    private String nama;
    private long harga;
    private int stok;

    protected ItemServis() {
    }

    protected ItemServis(int id, String kode, String nama, long harga, int stok) {
        this.id = id;
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    // ---- aturan bisnis, wajib di-override subclass ----
    public abstract String getJenis();

    /** Biaya (rupiah) untuk sejumlah item. */
    public abstract long hitungBiaya(int jumlah);

    /** Banyaknya stok yang terpakai; jasa tidak memakai stok. */
    public abstract int getPemakaianStok(int jumlah);

    /** Data khas subclass: durasi menit (Jasa) atau merk (Sparepart). */
    public abstract String getInfoKhusus();

    public abstract void setInfoKhusus(String info);

    public boolean isStokCukup(int jumlah) {
        return stok >= getPemakaianStok(jumlah);
    }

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
        this.kode = Validasi.wajib(kode, "Kode item").toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajib(nama, "Nama item");
    }

    public long getHarga() {
        return harga;
    }

    public void setHarga(long harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = Validasi.tidakNegatif(stok, "Stok");
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
