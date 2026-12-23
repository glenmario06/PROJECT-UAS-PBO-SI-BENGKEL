package id.ac.umk.sibengkel.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format tampilan rupiah dan tanggal Indonesia. */
public final class Format {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TANGGAL_PANJANG = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", INDONESIA);

    private Format() {
    }

    public static String rupiah(long nilai) {
        return "Rp" + NumberFormat.getIntegerInstance(INDONESIA).format(nilai);
    }

    /** Rupiah singkat untuk kartu angka, contoh Rp10,6 jt. Nilai di bawah 1 juta ditulis lengkap. */
    public static String rupiahRingkas(long nilai) {
        if (Math.abs(nilai) < 1_000_000) {
            return rupiah(nilai);
        }
        boolean miliar = Math.abs(nilai) >= 1_000_000_000;
        NumberFormat f = NumberFormat.getNumberInstance(INDONESIA);
        f.setMaximumFractionDigits(1);
        return "Rp" + f.format(nilai / (miliar ? 1e9 : 1e6)) + (miliar ? " M" : " jt");
    }

    public static String tanggal(LocalDate tanggal) {
        return tanggal.format(TANGGAL);
    }

    /** Contoh: Rabu, 23 Desember 2026. */
    public static String tanggalPanjang(LocalDate tanggal) {
        return tanggal.format(TANGGAL_PANJANG);
    }

    /** Mengubah teks menjadi bilangan bulat dengan pesan yang mudah dipahami. */
    public static int angka(String teks, String namaKolom) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaKolom + " harus berupa angka bulat.");
        }
    }
}
