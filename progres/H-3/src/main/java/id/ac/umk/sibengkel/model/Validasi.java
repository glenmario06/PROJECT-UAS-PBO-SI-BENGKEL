package id.ac.umk.sibengkel.model;

/** Pemeriksaan nilai yang dipakai bersama oleh setter class model. */
final class Validasi {
    private Validasi() {
    }

    static String wajib(String nilai, String namaKolom) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(namaKolom + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    static int tidakNegatif(int nilai, String namaKolom) {
        if (nilai < 0) {
            throw new IllegalArgumentException(namaKolom + " tidak boleh negatif.");
        }
        return nilai;
    }

    static int positif(int nilai, String namaKolom) {
        if (nilai <= 0) {
            throw new IllegalArgumentException(namaKolom + " harus lebih dari 0.");
        }
        return nilai;
    }
}
