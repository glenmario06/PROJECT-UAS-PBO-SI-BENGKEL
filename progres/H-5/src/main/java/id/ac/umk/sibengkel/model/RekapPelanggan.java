package id.ac.umk.sibengkel.model;

/** Satu baris hasil agregasi rekap servis per pelanggan. */
public record RekapPelanggan(String kode, String nama, String jenis, int jumlahServis,
                             int jumlahItem, long totalBiaya, long totalDiskon) {
    public long totalBayar() {
        return totalBiaya - totalDiskon;
    }
}
