package id.ac.umk.sibengkel.model;

import java.util.List;

/**
 * Isi laporan siap tampil. Preview, cetak, dan ekspor PDF memakai object yang sama.
 * Kolom mulai indeks kolomAngka ditampilkan rata kanan.
 */
public record Laporan(String judul, String namaFile, List<String> keterangan, String[] kolom,
                      int kolomAngka, List<String[]> baris, List<String[]> ringkasan, String catatan) {
}
