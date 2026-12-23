package id.ac.umk.sibengkel.model;

/** Satu-satunya tempat yang memilih subclass dari teks jenis (combo box / kolom tabel). */
public final class ModelFactory {
    private ModelFactory() {
    }

    public static Pelanggan buatPelanggan(String jenis) {
        return switch (jenis) {
            case "REGULER" -> new Reguler();
            case "MEMBER" -> new Member();
            default -> throw new IllegalArgumentException("Jenis pelanggan tidak dikenal: " + jenis);
        };
    }

    public static ItemServis buatItem(String jenis) {
        return switch (jenis) {
            case "JASA" -> new Jasa();
            case "SPAREPART" -> new Sparepart();
            default -> throw new IllegalArgumentException("Jenis item tidak dikenal: " + jenis);
        };
    }
}
