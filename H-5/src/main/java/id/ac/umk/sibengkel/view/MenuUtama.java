package id.ac.umk.sibengkel.view;

import com.formdev.flatlaf.FlatClientProperties;
import id.ac.umk.sibengkel.model.Petugas;
import id.ac.umk.sibengkel.util.Format;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Jendela utama: menu di sisi kiri, judul halaman di atas, isi halaman di tengah. */
public class MenuUtama extends JFrame {
    private static final String GAYA_MENU = "arc:8; borderWidth:0; focusWidth:0; innerFocusWidth:0;"
            + "margin:10,12,10,12; iconTextGap:12; font:+1;";
    private static final String MENU_BIASA = GAYA_MENU
            + "background:#0F172A; foreground:#CBD5E1; hoverBackground:#1E293B; pressedBackground:#1E293B";
    private static final String MENU_AKTIF = GAYA_MENU
            + "background:#F97316; foreground:#FFFFFF; hoverBackground:#F97316; pressedBackground:#EA580C; font:+1 bold";

    private final Petugas petugas;
    private final JPanel wadah = Tampilan.bening(new BorderLayout());
    private final JLabel lblJudul = Tampilan.teks("", 24f, Font.BOLD, Tema.TEKS);
    private final JLabel lblSub = Tampilan.teks("", 13f, Font.PLAIN, Tema.REDUP);
    private final List<JButton> daftarMenu = new ArrayList<>();
    private final List<String> ikonMenu = new ArrayList<>();
    private JButton menuItem;

    public MenuUtama(Petugas petugas) {
        super("SIBengkel - Sistem Informasi Bengkel Motor");
        this.petugas = petugas;

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Tema.NAVY);
        menu.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));
        menu.setPreferredSize(new Dimension(240, 0));
        menu.add(rataKiri(merek()));
        menu.add(Box.createVerticalStrut(22));
        JLabel lblMenu = Tampilan.teks("MENU UTAMA", 11f, Font.BOLD, Tema.REDUP);
        lblMenu.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 0));
        menu.add(rataKiri(lblMenu));

        JButton menuDashboard = tambahMenu(menu, "Dashboard", "dashboard", "Ringkasan aktivitas bengkel",
                () -> new PanelDashboard(this::bukaItemServis));
        tambahMenu(menu, "Data Pelanggan", "users", "Kelola data pelanggan Reguler dan Member", FormPelanggan::new);
        menuItem = tambahMenu(menu, "Item Servis", "package", "Jasa mekanik dan sparepart beserta stoknya",
                FormItemServis::new);
        tambahMenu(menu, "Transaksi Servis", "clipboard", "Catat servis baru dan pantau statusnya",
                () -> new FormServis(petugas));
        tambahMenu(menu, "Laporan", "file", "Nota servis dan rekap pendapatan per periode", FormLaporan::new);
        menu.add(Box.createVerticalGlue());
        menu.add(rataKiri(kartuPengguna()));

        JPanel kepala = Tampilan.bening(new BorderLayout());
        JPanel teksKepala = Tampilan.bening(new BorderLayout(0, 2));
        teksKepala.add(lblJudul, BorderLayout.NORTH);
        teksKepala.add(lblSub, BorderLayout.CENTER);
        kepala.add(teksKepala, BorderLayout.CENTER);
        JLabel tanggal = Tampilan.teks(Format.tanggalPanjang(LocalDate.now()), 13f, Font.BOLD, Tema.TEKS);
        tanggal.setIcon(Tampilan.ikon("calendar", 16, Tema.REDUP));
        tanggal.setIconTextGap(8);
        tanggal.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        Kartu chip = new Kartu();
        chip.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
        chip.add(tanggal);
        JPanel kanan = Tampilan.bening(new BorderLayout());
        kanan.add(chip, BorderLayout.NORTH);
        kepala.add(kanan, BorderLayout.EAST);

        JPanel konten = new JPanel(new BorderLayout(0, 20));
        konten.setBackground(Tema.LATAR);
        konten.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        konten.add(kepala, BorderLayout.NORTH);
        konten.add(wadah, BorderLayout.CENTER);

        add(menu, BorderLayout.WEST);
        add(konten, BorderLayout.CENTER);
        menuDashboard.doClick();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1280, layar.width), Math.min(760, layar.height));
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
    }

    private JComponent merek() {
        JLabel nama = Tampilan.teks("SIBengkel", 18f, Font.BOLD, Tema.PUTIH);
        JLabel sub = Tampilan.teks("Bengkel Servis Motor", 11f, Font.PLAIN, Tema.SAMAR);
        JPanel teks = Tampilan.bening(new BorderLayout(0, 1));
        teks.add(nama, BorderLayout.NORTH);
        teks.add(sub, BorderLayout.CENTER);
        JPanel panel = Tampilan.bening(new BorderLayout(12, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        panel.add(Tampilan.gelembungIkon("wrench", Tema.PUTIH, Tema.ORANYE, 40), BorderLayout.WEST);
        panel.add(teks, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return panel;
    }

    private JButton tambahMenu(JPanel menu, String judul, String ikon, String sub, Supplier<JComponent> halaman) {
        JButton tombol = new JButton(judul);
        tombol.setHorizontalAlignment(SwingConstants.LEFT);
        tombol.putClientProperty(FlatClientProperties.STYLE, MENU_BIASA);
        tombol.setIcon(Tampilan.ikon(ikon, 20, Tema.SAMAR));
        tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        tombol.addActionListener(e -> buka(tombol, judul, sub, halaman.get()));
        daftarMenu.add(tombol);
        ikonMenu.add(ikon);
        menu.add(rataKiri(tombol));
        menu.add(Box.createVerticalStrut(4));
        return tombol;
    }

    private JComponent kartuPengguna() {
        String[] kata = petugas.getNama().trim().split("\\s+");
        String inisial = (kata[0].substring(0, 1) + (kata.length > 1 ? kata[1].substring(0, 1) : "")).toUpperCase();
        JLabel avatar = Tampilan.teks(inisial, 13f, Font.BOLD, Tema.PUTIH);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        JComponent bulatan = Tampilan.latarBulat(avatar, Tema.ORANYE, 18);
        bulatan.setPreferredSize(new Dimension(36, 36));

        JPanel teks = Tampilan.bening(new BorderLayout(0, 1));
        teks.add(Tampilan.teks(petugas.getNama(), 12f, Font.BOLD, Tema.PUTIH), BorderLayout.NORTH);
        teks.add(Tampilan.teks("@" + petugas.getUsername(), 11f, Font.PLAIN, Tema.SAMAR), BorderLayout.CENTER);

        JButton keluar = new JButton(Tampilan.ikon("logout", 18, Tema.SAMAR));
        keluar.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        keluar.putClientProperty(FlatClientProperties.STYLE, "hoverBackground:#334155; pressedBackground:#475569; margin:4,4,4,4");
        keluar.setToolTipText("Logout");
        keluar.addActionListener(e -> logout());

        JPanel isi = Tampilan.bening(new BorderLayout(10, 0));
        isi.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 4));
        isi.add(bulatan, BorderLayout.WEST);
        isi.add(teks, BorderLayout.CENTER);
        isi.add(keluar, BorderLayout.EAST);
        JComponent kartu = Tampilan.latarBulat(isi, Tema.NAVY_TERANG, 10);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return kartu;
    }

    private static JComponent rataKiri(JComponent komponen) {
        komponen.setAlignmentX(LEFT_ALIGNMENT);
        return komponen;
    }

    private void buka(JButton aktif, String judul, String sub, JComponent halaman) {
        for (int i = 0; i < daftarMenu.size(); i++) {
            JButton tombol = daftarMenu.get(i);
            boolean dipilih = tombol == aktif;
            tombol.putClientProperty(FlatClientProperties.STYLE, dipilih ? MENU_AKTIF : MENU_BIASA);
            tombol.setIcon(Tampilan.ikon(ikonMenu.get(i), 20, dipilih ? Tema.PUTIH : Tema.SAMAR));
        }
        lblJudul.setText(judul);
        lblSub.setText(sub);
        wadah.removeAll();
        wadah.add(halaman, BorderLayout.CENTER);
        wadah.revalidate();
        wadah.repaint();
    }

    private void bukaItemServis() {
        menuItem.doClick();
    }

    private void logout() {
        dispose();
        new FormLogin().setVisible(true);
    }
}
