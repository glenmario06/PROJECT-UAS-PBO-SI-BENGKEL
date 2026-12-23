package id.ac.umk.sibengkel.model;

/** Suku cadang: biaya = (harga + ongkos pasang) x jumlah dan mengurangi stok. */
public class Sparepart extends ItemServis {
    public static final long ONGKOS_PASANG = 5_000;

    private String merk;

    public Sparepart() {
        super();
    }

    public Sparepart(int id, String kode, String nama, long harga, int stok, String merk) {
        super(id, kode, nama, harga, stok);
        setMerk(merk);
    }

    @Override
    public String getJenis() {
        return "SPAREPART";
    }

    @Override
    public long hitungBiaya(int jumlah) {
        return (getHarga() + ONGKOS_PASANG) * jumlah;
    }

    @Override
    public int getPemakaianStok(int jumlah) {
        return jumlah;
    }

    @Override
    public String getInfoKhusus() {
        return getMerk();
    }

    @Override
    public void setInfoKhusus(String info) {
        setMerk(info);
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = Validasi.wajib(merk, "Merk");
    }
}
