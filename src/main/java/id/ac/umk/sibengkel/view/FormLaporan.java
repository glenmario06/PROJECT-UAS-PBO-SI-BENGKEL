package id.ac.umk.sibengkel.view;

import com.formdev.flatlaf.FlatClientProperties;
import id.ac.umk.sibengkel.model.Laporan;
import id.ac.umk.sibengkel.service.LaporanService;
import id.ac.umk.sibengkel.util.Pesan;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.stream.IntStream;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/** Pilihan parameter laporan L1 dan L2, ditambah pratinjau rekap. */
public class FormLaporan extends JPanel {
    private final LaporanService laporanService = new LaporanService();
    private final JTextField txtNoServis = new JTextField();
    private final JSpinner spAwal = pemilihTanggal(LocalDate.now().withDayOfMonth(1));
    private final JSpinner spAkhir = pemilihTanggal(LocalDate.now());
    private final JPanel wadahPratinjau = Tampilan.bening(new BorderLayout());
    private final JLabel lblRingkasan = Tampilan.teks(" ", 14f, Font.BOLD, Tema.TEKS);
    private final Kartu kartuPratinjau = new Kartu("Pratinjau Rekap", "");
    private Laporan rekapTerakhir;

    public FormLaporan() {
        super(new BorderLayout(0, 20));
        setOpaque(false);
        txtNoServis.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "SRV-20261218-001");

        Kartu nota = new Kartu("L1 - Nota Servis", "Satu transaksi lengkap dengan detail item",
                Tampilan.gelembungIkon("file", Tema.ORANYE, Tema.ORANYE_MUDA, 44));
        JPanel barisNota = Tampilan.bening(new BorderLayout(10, 0));
        barisNota.add(txtNoServis, BorderLayout.CENTER);
        barisNota.add(Tampilan.tombolUtama("Tampilkan Nota", this::tampilkanNota), BorderLayout.EAST);
        nota.add(Tampilan.tumpuk(0, Tampilan.isian("No. servis", barisNota)), BorderLayout.CENTER);

        Kartu rekap = new Kartu("L2 - Rekap per Periode", "Servis selesai dikelompokkan per pelanggan",
                Tampilan.gelembungIkon("calendar", Tema.HIJAU, Tema.HIJAU_MUDA, 44));
        JPanel barisRekap = Tampilan.bening(new BorderLayout(10, 0));
        barisRekap.add(Tampilan.sejajar(10, Tampilan.isian("Tanggal awal", spAwal),
                Tampilan.isian("Tanggal akhir", spAkhir)), BorderLayout.CENTER);
        JPanel tombolRekap = Tampilan.bening(new BorderLayout());
        tombolRekap.add(Tampilan.tombolUtama("Tampilkan Rekap", this::tampilkanRekap), BorderLayout.SOUTH);
        barisRekap.add(tombolRekap, BorderLayout.EAST);
        rekap.add(Tampilan.tumpuk(0, barisRekap), BorderLayout.CENTER);

        JPanel atas = Tampilan.bening(new GridLayout(1, 2, 20, 0));
        atas.add(nota);
        atas.add(rekap);
        add(atas, BorderLayout.NORTH);

        kartuPratinjau.setKananJudul(Tampilan.baris(
                Tampilan.tombol("Cetak", this::bukaPratinjauCetak),
                Tampilan.tombolUtama("Ekspor PDF", this::bukaPratinjauCetak)));
        JPanel isiPratinjau = Tampilan.bening(new BorderLayout(0, 12));
        isiPratinjau.add(wadahPratinjau, BorderLayout.CENTER);
        isiPratinjau.add(lblRingkasan, BorderLayout.SOUTH);
        kartuPratinjau.add(isiPratinjau, BorderLayout.CENTER);
        add(kartuPratinjau, BorderLayout.CENTER);
        muatPratinjau(false);
    }

    private void tampilkanNota() {
        try {
            if (txtNoServis.getText().isBlank()) {
                throw new IllegalArgumentException("No. servis wajib diisi, contoh: SRV-20261218-001.");
            }
            new PreviewLaporan(this, laporanService.buatNota(txtNoServis.getText())).setVisible(true);
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.galat(this, e);
        }
    }

    private void tampilkanRekap() {
        muatPratinjau(true);
    }

    /** Mengisi tabel pratinjau L2. Saat halaman dibuka, periode kosong tidak dianggap galat. */
    private void muatPratinjau(boolean tampilkanGalat) {
        wadahPratinjau.removeAll();
        try {
            rekapTerakhir = laporanService.buatRekap(tanggal(spAwal), tanggal(spAkhir));
            DefaultTableModel model = Tampilan.modelTabel(rekapTerakhir.kolom());
            rekapTerakhir.baris().forEach(b -> model.addRow(b));
            int[] kanan = IntStream.range(rekapTerakhir.kolomAngka(), rekapTerakhir.kolom().length).toArray();
            JTable tabel = Tampilan.tabel(model, kanan);
            int kolomJenis = java.util.Arrays.asList(rekapTerakhir.kolom()).indexOf("Jenis");
            if (kolomJenis >= 0) {
                Tampilan.labelWarna(tabel, kolomJenis);
            }
            wadahPratinjau.add(Tampilan.gulir(tabel), BorderLayout.CENTER);
            StringBuilder ringkas = new StringBuilder();
            for (String[] r : rekapTerakhir.ringkasan()) {
                ringkas.append(ringkas.isEmpty() ? "" : "     |     ").append(r[0]).append(": ").append(r[1]);
            }
            lblRingkasan.setText(ringkas.toString());
            kartuPratinjau.setSub(String.join("  ", rekapTerakhir.keterangan()));
        } catch (SQLException | IllegalArgumentException e) {
            rekapTerakhir = null;
            JLabel kosong = Tampilan.keterangan(e.getMessage() == null ? "Belum ada data." : e.getMessage());
            kosong.setHorizontalAlignment(JLabel.CENTER);
            wadahPratinjau.add(kosong, BorderLayout.CENTER);
            lblRingkasan.setText(" ");
            kartuPratinjau.setSub("Pilih periode lalu tekan Tampilkan Rekap");
            if (tampilkanGalat) {
                Pesan.galat(this, e);
            }
        }
        wadahPratinjau.revalidate();
        wadahPratinjau.repaint();
    }

    /** Cetak dan ekspor PDF memakai jendela pratinjau yang sama dengan sebelumnya. */
    private void bukaPratinjauCetak() {
        if (rekapTerakhir == null) {
            Pesan.galat(this, new IllegalArgumentException("Tampilkan rekap dulu."));
            return;
        }
        new PreviewLaporan(this, rekapTerakhir).setVisible(true);
    }

    private static JSpinner pemilihTanggal(LocalDate awal) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd-MM-yyyy"));
        spinner.setValue(Date.from(awal.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        return spinner;
    }

    private static LocalDate tanggal(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
