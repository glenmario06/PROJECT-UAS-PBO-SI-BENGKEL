package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.model.Laporan;
import id.ac.umk.sibengkel.util.LaporanPdf;
import id.ac.umk.sibengkel.util.Pesan;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/** Preview laporan pada lembar putih, dengan tombol cetak dan ekspor PDF. */
public class PreviewLaporan extends JDialog implements Printable {
    private final Laporan laporan;
    private final JPanel kertas = new JPanel();

    public PreviewLaporan(Component induk, Laporan laporan) {
        super(SwingUtilities.getWindowAncestor(induk), "Preview - " + laporan.judul(),
                ModalityType.APPLICATION_MODAL);
        this.laporan = laporan;
        susunKertas();
        JPanel meja = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 16));
        meja.setBackground(Tema.LATAR);
        meja.add(kertas);
        add(new JScrollPane(meja), BorderLayout.CENTER);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        tombol.setBackground(Tema.PUTIH);
        tombol.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS));
        tombol.add(Tampilan.tombol("Tutup", this::dispose));
        tombol.add(Tampilan.tombol("Ekspor PDF", this::eksporPdf));
        tombol.add(Tampilan.tombolUtama("Cetak", this::cetak));
        add(tombol, BorderLayout.SOUTH);
        setSize(860, 600);
        setLocationRelativeTo(induk);
    }

    private void susunKertas() {
        kertas.setLayout(new BoxLayout(kertas, BoxLayout.Y_AXIS));
        kertas.setBackground(Color.WHITE);
        kertas.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        tambah(Tampilan.teks("SIBengkel - Bengkel Servis Motor", 12f, Font.BOLD, Tema.ORANYE));
        JLabel judul = Tampilan.judul(laporan.judul());
        judul.setBorder(BorderFactory.createEmptyBorder(4, 0, 10, 0));
        tambah(judul);
        laporan.keterangan().forEach(teks -> tambah(new JLabel(teks)));

        DefaultTableModel model = Tampilan.modelTabel(laporan.kolom());
        laporan.baris().forEach(model::addRow);
        int banyakAngka = laporan.kolom().length - laporan.kolomAngka();
        int[] kolomKanan = new int[banyakAngka];
        for (int i = 0; i < banyakAngka; i++) {
            kolomKanan[i] = laporan.kolomAngka() + i;
        }
        JTable tabel = Tampilan.tabel(model, kolomKanan);
        tabel.setRowHeight(30);
        for (int i = 0; i < laporan.kolom().length; i++) {
            String kolom = laporan.kolom()[i];
            boolean sempit = kolom.equals("Servis") || (kolom.equals("Item") && i > 1);
            tabel.getColumnModel().getColumn(i).setPreferredWidth(i == 0 ? 75 : i == 1 ? 130 : sempit ? 60 : kolom.startsWith("Total") ? 105 : 95);
        }
        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBackground(Color.WHITE);
        panelTabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        panelTabel.add(tabel.getTableHeader(), BorderLayout.NORTH);
        panelTabel.add(tabel, BorderLayout.CENTER);
        // tinggi dihitung dari ukuran header dan baris yang sebenarnya, bukan angka tetap
        Insets tepi = panelTabel.getInsets();
        int tinggi = tepi.top + tepi.bottom + tabel.getTableHeader().getPreferredSize().height
                + tabel.getRowHeight() * tabel.getRowCount();
        panelTabel.setPreferredSize(new Dimension(700, tinggi));
        tambah(panelTabel);

        for (String[] baris : laporan.ringkasan()) {
            JLabel label = new JLabel(baris[0] + " : " + baris[1]);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
            tambah(label);
        }
        JLabel catatan = new JLabel(laporan.catatan());
        catatan.setForeground(Tampilan.REDUP);
        catatan.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        tambah(catatan);
    }

    private void tambah(JComponent komponen) {
        komponen.setAlignmentX(Component.LEFT_ALIGNMENT);
        kertas.add(komponen);
    }

    private void cetak() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(laporan.namaFile());
        job.setPrintable(this);
        try {
            if (job.printDialog()) {
                job.print();
            }
        } catch (PrinterException e) {
            Pesan.galat(this, new IOException("Gagal mencetak: " + e.getMessage()));
        }
    }

    /** Lembar diperkecil selebar halaman, lalu dilanjutkan ke halaman berikutnya bila panjang. */
    @Override
    public int print(Graphics g, PageFormat format, int halaman) {
        double skala = Math.min(1, format.getImageableWidth() / kertas.getWidth());
        double tinggiHalaman = format.getImageableHeight() / skala;
        if (halaman * tinggiHalaman >= kertas.getHeight()) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.translate(format.getImageableX(), format.getImageableY());
        g2.scale(skala, skala);
        g2.translate(0, -halaman * tinggiHalaman);
        kertas.printAll(g2);
        return PAGE_EXISTS;
    }

    private void eksporPdf() {
        JFileChooser pilih = new JFileChooser();
        pilih.setSelectedFile(new File(laporan.namaFile() + ".pdf"));
        if (pilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            LaporanPdf.ekspor(laporan, pilih.getSelectedFile());
            Pesan.info(this, "PDF tersimpan di:\n" + pilih.getSelectedFile().getAbsolutePath());
        } catch (IOException e) {
            Pesan.galat(this, new IOException("PDF gagal disimpan. Tutup file lama bila sedang terbuka."));
        }
    }
}
