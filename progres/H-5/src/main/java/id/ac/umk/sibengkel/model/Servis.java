package id.ac.umk.sibengkel.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Header transaksi servis beserta daftar detailnya. */
public class Servis {
    public static final String PROSES = "PROSES";
    public static final String SELESAI = "SELESAI";
    public static final String BATAL = "BATAL";

    private int id;
    private String noServis;
    private LocalDate tanggal = LocalDate.now();
    private Pelanggan pelanggan; // aggregation
    private Petugas petugas;     // association
    private String keluhan;
    private String status = PROSES;
    private Long diskonTersimpan; // terisi hanya untuk servis yang dimuat dari database
    private final List<DetailServis> daftarDetail = new ArrayList<>(); // composition

    public Servis() {
    }

    public Servis(Pelanggan pelanggan, Petugas petugas, String keluhan) {
        setPelanggan(pelanggan);
        setPetugas(petugas);
        setKeluhan(keluhan);
    }

    // ---- overloading: tambahDetail ----
    public void tambahDetail(ItemServis item) {
        tambahDetail(item, 1);
    }

    /** Bila item sudah ada di daftar, jumlahnya digabung. */
    public void tambahDetail(ItemServis item, int jumlah) {
        if (item == null) {
            throw new IllegalArgumentException("Item servis belum dipilih.");
        }
        for (DetailServis d : daftarDetail) {
            if (d.getItem().getKode().equals(item.getKode())) {
                d.setJumlah(d.getJumlah() + Validasi.positif(jumlah, "Jumlah"));
                return;
            }
        }
        daftarDetail.add(new DetailServis(item, jumlah));
    }

    /** Memuat detail yang sudah tersimpan di database. */
    public void muatDetail(ItemServis item, int jumlah, long harga, long subtotal) {
        daftarDetail.add(new DetailServis(item, jumlah, harga, subtotal));
    }

    /** Diskon transaksi lama tidak ikut berubah walau jenis pelanggan kini berbeda. */
    public void muatDiskon(long diskon) {
        this.diskonTersimpan = diskon;
    }

    public void hapusDetail(int indeks) {
        daftarDetail.remove(indeks);
    }

    /** Loop atas ItemServis (upcasting) tanpa instanceof maupun if jenis. */
    public long getTotalBiaya() {
        long total = 0;
        for (DetailServis d : daftarDetail) {
            total += d.getSubtotal();
        }
        return total;
    }

    public long getDiskon() {
        if (diskonTersimpan != null) {
            return diskonTersimpan;
        }
        return pelanggan == null ? 0 : pelanggan.hitungDiskon(getTotalBiaya());
    }

    public long getTotalBayar() {
        return getTotalBiaya() - getDiskon();
    }

    // ---- getter / setter ----
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoServis() {
        return noServis;
    }

    public void setNoServis(String noServis) {
        this.noServis = Validasi.wajib(noServis, "No. servis");
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan belum dipilih.");
        }
        this.pelanggan = pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas belum login.");
        }
        this.petugas = petugas;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = Validasi.wajib(keluhan, "Keluhan");
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!PROSES.equals(status) && !SELESAI.equals(status) && !BATAL.equals(status)) {
            throw new IllegalArgumentException("Status servis tidak dikenal: " + status);
        }
        this.status = status;
    }

    public List<DetailServis> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }
}
