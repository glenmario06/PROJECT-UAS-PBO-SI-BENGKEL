package id.ac.umk.sibengkel.model;

/** Satu baris item di dalam Servis (composition: hanya dibuat oleh Servis). */
public class DetailServis {
    private ItemServis item;
    private int jumlah;
    private long harga;
    private long subtotal;

    public DetailServis() {
    }

    DetailServis(ItemServis item, int jumlah) {
        this.item = item;
        this.harga = item.getHarga();
        setJumlah(jumlah);
    }

    /** Dipakai saat memuat data lama: harga dan subtotal mengikuti yang tersimpan. */
    DetailServis(ItemServis item, int jumlah, long harga, long subtotal) {
        this.item = item;
        this.jumlah = jumlah;
        this.harga = harga;
        this.subtotal = subtotal;
    }

    public ItemServis getItem() {
        return item;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = Validasi.positif(jumlah, "Jumlah");
        this.subtotal = item.hitungBiaya(jumlah); // dynamic binding: Jasa atau Sparepart
    }

    public long getHarga() {
        return harga;
    }

    public long getSubtotal() {
        return subtotal;
    }
}
