package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.service.LaporanService;
import id.ac.umk.sibengkel.util.Pesan;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

/** Pilihan parameter laporan L1 dan L2. */
public class FormLaporan extends JPanel {
    private final LaporanService laporanService = new LaporanService();
    private final JTextField txtNoServis = new JTextField(18);
    private final JSpinner spAwal = pemilihTanggal(LocalDate.now().withDayOfMonth(1));
    private final JSpinner spAkhir = pemilihTanggal(LocalDate.now());

    public FormLaporan() {
        setLayout(new BorderLayout(0, 12));
        add(Tampilan.judul("Laporan"), BorderLayout.NORTH);

        JPanel nota = Tampilan.panelIsian("Nota servis (per nomor transaksi)");
        Tampilan.isian(nota, 0, new JLabel("No. servis"), txtNoServis);
        Tampilan.isian(nota, 1, new JLabel(""), Tampilan.baris(
                Tampilan.tombolUtama("Tampilkan Nota", this::tampilkanNota)));

        JPanel rekap = Tampilan.panelIsian("Rekap servis per periode");
        Tampilan.isian(rekap, 0, new JLabel("Tanggal awal"), spAwal);
        Tampilan.isian(rekap, 1, new JLabel("Tanggal akhir"), spAkhir);
        Tampilan.isian(rekap, 2, new JLabel(""), Tampilan.baris(
                Tampilan.tombolUtama("Tampilkan Rekap", this::tampilkanRekap)));

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.add(nota);
        isi.add(rekap);
        add(Tampilan.rataAtas(isi, 440), BorderLayout.WEST);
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
        try {
            new PreviewLaporan(this, laporanService.buatRekap(tanggal(spAwal), tanggal(spAkhir))).setVisible(true);
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.galat(this, e);
        }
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
