package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.model.Petugas;
import id.ac.umk.sibengkel.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Jendela utama: menu di sisi kiri, form yang dipilih di sisi kanan. */
public class MenuUtama extends JFrame {
    private final JPanel wadah = new JPanel(new BorderLayout());

    public MenuUtama(Petugas petugas) {
        super("SIBengkel - Sistem Informasi Bengkel Motor");
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 8));
        menu.setOpaque(false);
        menu.add(tombolMenu("Beranda", () -> buka(beranda(petugas))));
        menu.add(tombolMenu("Data Pelanggan", () -> buka(new FormPelanggan())));
        menu.add(tombolMenu("Data Item Servis", () -> buka(new FormItemServis())));
        menu.add(tombolMenu("Transaksi Servis", () -> buka(new FormServis(petugas))));
        menu.add(tombolMenu("Laporan", () -> buka(new FormLaporan())));
        menu.add(tombolMenu("Logout", this::logout));

        JLabel merek = new JLabel("SIBengkel");
        merek.setForeground(Color.WHITE);
        merek.setFont(merek.getFont().deriveFont(Font.BOLD, 22f));
        merek.setBorder(BorderFactory.createEmptyBorder(4, 0, 20, 0));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(merek, BorderLayout.NORTH);
        atas.add(menu, BorderLayout.CENTER);

        JPanel sisi = new JPanel(new BorderLayout());
        sisi.setBackground(Tampilan.UTAMA);
        sisi.setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 14));
        sisi.setPreferredSize(new Dimension(190, 0));
        sisi.add(atas, BorderLayout.NORTH);

        wadah.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        add(sisi, BorderLayout.WEST);
        add(wadah, BorderLayout.CENTER);
        buka(beranda(petugas));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1260, 700);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
    }

    private JButton tombolMenu(String teks, Runnable aksi) {
        JButton tombol = Tampilan.tombol(teks, aksi);
        tombol.setHorizontalAlignment(SwingConstants.LEFT);
        tombol.setPreferredSize(new Dimension(160, 36));
        return tombol;
    }

    private void buka(JPanel panel) {
        wadah.removeAll();
        wadah.add(panel, BorderLayout.CENTER);
        wadah.revalidate();
        wadah.repaint();
    }

    private JPanel beranda(Petugas petugas) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.add(Tampilan.judul("Selamat datang, " + petugas.getNama()));
        panel.add(new JLabel("Tanggal: " + Format.tanggal(LocalDate.now())));
        panel.add(new JLabel("Pilih menu di sebelah kiri untuk mulai bekerja."));
        JPanel luar = new JPanel(new BorderLayout());
        luar.add(panel, BorderLayout.NORTH);
        return luar;
    }

    private void logout() {
        dispose();
        new FormLogin().setVisible(true);
    }
}
