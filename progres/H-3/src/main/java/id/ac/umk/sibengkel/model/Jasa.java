package id.ac.umk.sibengkel.model;

/** Jasa mekanik: biaya = tarif x jumlah dan tidak memakai stok. */
public class Jasa extends ItemServis {
    private int durasiMenit;

    public Jasa() {
        super();
    }

    public Jasa(int id, String kode, String nama, long tarif, int durasiMenit) {
        super(id, kode, nama, tarif, 0);
        setDurasiMenit(durasiMenit);
    }

    @Override
    public String getJenis() {
        return "JASA";
    }

    @Override
    public long hitungBiaya(int jumlah) {
        return getHarga() * jumlah;
    }

    @Override
    public int getPemakaianStok(int jumlah) {
        return 0;
    }

    @Override
    public String getInfoKhusus() {
        return String.valueOf(durasiMenit);
    }

    @Override
    public void setInfoKhusus(String info) {
        try {
            setDurasiMenit(Integer.parseInt(Validasi.wajib(info, "Durasi")));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Durasi harus berupa angka (menit).");
        }
    }

    public int getDurasiMenit() {
        return durasiMenit;
    }

    public void setDurasiMenit(int durasiMenit) {
        this.durasiMenit = Validasi.positif(durasiMenit, "Durasi");
    }
}
