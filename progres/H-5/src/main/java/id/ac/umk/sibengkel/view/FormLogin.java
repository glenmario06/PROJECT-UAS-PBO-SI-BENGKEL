package id.ac.umk.sibengkel.view;

import com.formdev.flatlaf.FlatClientProperties;
import id.ac.umk.sibengkel.dao.PersiapanDatabase;
import id.ac.umk.sibengkel.dao.PetugasDao;
import id.ac.umk.sibengkel.model.Petugas;
import id.ac.umk.sibengkel.util.Pesan;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Halaman masuk: panel merek di kiri, kartu login di kanan. */
public class FormLogin extends JFrame {
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final PetugasDao petugasDao = new PetugasDao();

    public FormLogin() {
        super("Login - SIBengkel");
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "admin");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Password");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
        Dimension tinggi = new Dimension(340, 42);
        txtUsername.setPreferredSize(tinggi);
        txtPassword.setPreferredSize(tinggi);

        JButton btnMasuk = Tampilan.tombolUtama("Masuk", this::masuk);
        btnMasuk.setPreferredSize(tinggi);

        Kartu kartu = new Kartu();
        kartu.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));
        JLabel hint = Tampilan.keterangan("Database dibuat otomatis saat login pertama.");
        hint.setIcon(Tampilan.ikon("info", 14, Tema.SAMAR));
        hint.setIconTextGap(6);
        kartu.add(Tampilan.tumpuk(16,
                Tampilan.teks("Selamat datang", 24f, Font.BOLD, Tema.TEKS),
                Tampilan.keterangan("Masuk sebagai petugas bengkel untuk melanjutkan."),
                Tampilan.isian("Username", txtUsername),
                Tampilan.isian("Password", txtPassword),
                btnMasuk,
                hint), BorderLayout.CENTER);
        kartu.setPreferredSize(new Dimension(420, 430));

        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setBackground(Tema.LATAR);
        kanan.add(kartu);

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(panelMerek(), BorderLayout.WEST);
        isi.add(kanan, BorderLayout.CENTER);
        setContentPane(isi);
        getRootPane().setDefaultButton(btnMasuk);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 640);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);
    }

    /** Panel navy dengan lingkaran dekoratif, logo, tagline, dan tiga keunggulan. */
    private JComponent panelMerek() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(249, 115, 22, 40));
                g2.fillOval(getWidth() - 220, -140, 380, 380);
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillOval(-120, getHeight() - 220, 320, 320);
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(480, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(48, 48, 36, 48));

        JPanel logo = Tampilan.bening(new BorderLayout(12, 0));
        logo.add(Tampilan.gelembungIkon("wrench", Tema.PUTIH, Tema.ORANYE, 48), BorderLayout.WEST);
        JPanel namaLogo = Tampilan.bening(new BorderLayout());
        namaLogo.add(Tampilan.teks("SIBengkel", 22f, Font.BOLD, Tema.PUTIH), BorderLayout.CENTER);
        logo.add(namaLogo, BorderLayout.CENTER);

        JComponent[] fitur = {
                fitur("Data pelanggan Reguler dan Member"),
                fitur("Transaksi servis dengan stok otomatis"),
                fitur("Nota dan rekap pendapatan siap cetak")};
        JLabel tagline1 = Tampilan.teks("Kelola bengkel servis", 30f, Font.BOLD, Tema.PUTIH);
        JLabel tagline2 = Tampilan.teks("motor jadi lebih rapi.", 30f, Font.BOLD, Tema.ORANYE);
        JLabel penjelas = Tampilan.teks("<html>Catat pelanggan, item servis, dan transaksi<br>dalam satu aplikasi.</html>",
                14f, Font.PLAIN, Tema.SAMAR);
        JPanel tengah = Tampilan.tumpuk(10, tagline1, tagline2, penjelas, Tampilan.bening(null),
                fitur[0], fitur[1], fitur[2]);
        tengah.setBorder(BorderFactory.createEmptyBorder(90, 0, 0, 0));

        panel.add(logo, BorderLayout.NORTH);
        panel.add(tengah, BorderLayout.CENTER);
        panel.add(Tampilan.teks("UAS Praktek PBO 2026/2027", 11f, Font.PLAIN, Tema.REDUP), BorderLayout.SOUTH);
        return panel;
    }

    private static JComponent fitur(String teks) {
        JLabel label = Tampilan.teks(teks, 13f, Font.PLAIN, new Color(0xCBD5E1));
        label.setIcon(Tampilan.ikon("check", 16, Tema.ORANYE));
        label.setIconTextGap(10);
        return label;
    }

    private void masuk() {
        try {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                throw new IllegalArgumentException("Username dan password wajib diisi.");
            }
            new PersiapanDatabase().pastikanAda();
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                throw new IllegalArgumentException("Username atau password salah.");
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.galat(this, e);
        }
    }
}
