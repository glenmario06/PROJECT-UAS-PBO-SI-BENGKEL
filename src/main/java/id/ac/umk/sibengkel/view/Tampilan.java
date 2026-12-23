package id.ac.umk.sibengkel.view;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Komponen tampilan yang dipakai ulang oleh semua form (mengikuti komponen di Figma). */
final class Tampilan {
    static final Color REDUP = Tema.REDUP;

    private static final String GAYA_UTAMA = "background:#F97316; foreground:#FFFFFF; hoverBackground:#EA580C;"
            + "pressedBackground:#C2410C; borderWidth:0; focusWidth:0; font:bold";
    private static final String GAYA_KEDUA = "background:#FFFFFF; foreground:#0F172A; borderColor:#CBD5E1;"
            + "hoverBackground:#F8FAFC; hoverBorderColor:#94A3B8; focusWidth:0; font:bold";
    private static final String GAYA_BAHAYA = "background:#FEE2E2; foreground:#DC2626; hoverBackground:#FECACA;"
            + "pressedBackground:#FCA5A5; borderWidth:0; focusWidth:0; font:bold";

    /** Warna [teks, latar] untuk label jenis dan status. */
    private static final Map<String, Color[]> WARNA_LABEL = Map.of(
            "MEMBER", new Color[] {Tema.BIRU, Tema.BIRU_MUDA},
            "REGULER", new Color[] {Tema.ABU, Tema.GARIS},
            "JASA", new Color[] {Tema.UNGU, Tema.UNGU_MUDA},
            "SPAREPART", new Color[] {Tema.KUNING, Tema.KUNING_MUDA},
            "PROSES", new Color[] {Tema.KUNING, Tema.KUNING_MUDA},
            "SELESAI", new Color[] {Tema.HIJAU, Tema.HIJAU_MUDA},
            "BATAL", new Color[] {Tema.MERAH, Tema.MERAH_MUDA});

    private Tampilan() {
    }

    // ---- teks ----
    static JLabel teks(String isi, float ukuran, int gaya, Color warna) {
        JLabel label = new JLabel(isi);
        label.setFont(new Font(Tema.FONT, gaya, Math.round(ukuran)).deriveFont(ukuran));
        label.setForeground(warna);
        return label;
    }

    static JLabel judul(String isi) {
        return teks(isi, 22f, Font.BOLD, Tema.TEKS);
    }

    static JLabel keterangan(String isi) {
        return teks(isi, 12f, Font.PLAIN, Tema.REDUP);
    }

    // ---- tombol ----
    static JButton tombol(String isi, Runnable aksi) {
        return buatTombol(isi, aksi, GAYA_KEDUA);
    }

    static JButton tombolUtama(String isi, Runnable aksi) {
        return buatTombol(isi, aksi, GAYA_UTAMA);
    }

    static JButton tombolBahaya(String isi, Runnable aksi) {
        return buatTombol(isi, aksi, GAYA_BAHAYA);
    }

    private static JButton buatTombol(String isi, Runnable aksi, String gaya) {
        JButton tombol = new JButton(isi);
        tombol.putClientProperty(FlatClientProperties.STYLE, gaya);
        tombol.addActionListener(e -> aksi.run());
        return tombol;
    }

    // ---- panel dan susunan ----
    /** Panel tembus pandang, untuk menyusun komponen di atas latar abu-abu atau kartu. */
    static JPanel bening(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel baris(Component... isi) {
        JPanel panel = bening(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (Component c : isi) {
            panel.add(c);
        }
        return panel;
    }

    /** Komponen berdampingan dengan lebar sama. */
    static JPanel sejajar(int jarak, Component... isi) {
        JPanel panel = bening(new GridLayout(1, isi.length, jarak, 0));
        for (Component c : isi) {
            panel.add(c);
        }
        return panel;
    }

    /** Menumpuk komponen dari atas ke bawah, selebar panel, sisa ruang di bawah. */
    static JPanel tumpuk(int jarak, Component... isi) {
        JPanel panel = bening(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTH;
        for (int i = 0; i < isi.length; i++) {
            g.gridy = i;
            g.insets = new Insets(i == 0 ? 0 : jarak, 0, 0, 0);
            panel.add(isi[i], g);
        }
        g.gridy = isi.length;
        g.weighty = 1;
        panel.add(bening(null), g);
        return panel;
    }

    /** Label kecil di atas kolom isian. */
    static JPanel isian(String label, JComponent kolom) {
        return isian(new JLabel(label), kolom);
    }

    static JPanel isian(JLabel label, JComponent kolom) {
        label.setFont(new Font(Tema.FONT, Font.BOLD, 12));
        label.setForeground(Tema.REDUP);
        label.setLabelFor(kolom);
        JPanel panel = bening(new BorderLayout(0, 6));
        panel.add(label, BorderLayout.NORTH);
        panel.add(kolom, BorderLayout.CENTER);
        return panel;
    }

    static JComponent garis() {
        JPanel garis = new JPanel();
        garis.setBackground(Tema.GARIS);
        garis.setPreferredSize(new Dimension(10, 1));
        garis.setMinimumSize(new Dimension(10, 1));
        return garis;
    }

    /** Kotak info berwarna biru muda dengan ikon. */
    static JComponent kotakInfo(JLabel isi) {
        isi.setIcon(new Ikon("info", 16, Tema.BIRU));
        isi.setIconTextGap(8);
        isi.setForeground(Tema.BIRU);
        isi.setFont(new Font(Tema.FONT, Font.BOLD, 12));
        isi.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        return latarBulat(isi, Tema.BIRU_MUDA, 8);
    }

    /** Membungkus komponen dengan latar bersudut bulat. */
    static JComponent latarBulat(JComponent isi, Color warna, int sudut) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warna);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), sudut * 2, sudut * 2);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.add(isi);
        return panel;
    }

    /** Ikon di dalam kotak berwarna, dipakai pada kartu statistik dan laporan. */
    static JComponent gelembungIkon(String ikon, Color warnaIkon, Color warnaLatar, int ukuran) {
        JLabel label = new JLabel(new Ikon(ikon, ukuran / 2, warnaIkon), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warnaLatar);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), ukuran / 2, ukuran / 2);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        Dimension d = new Dimension(ukuran, ukuran);
        label.setPreferredSize(d);
        label.setMinimumSize(d);
        label.setMaximumSize(d);
        return label;
    }

    /** Label kecil berbentuk pil, misalnya MEMBER atau 8 pcs. */
    static JLabel lencana(String isi, Color warnaTeks, Color warnaLatar) {
        JLabel label = new JLabel(isi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(warnaLatar);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setFont(new Font(Tema.FONT, Font.BOLD, 11));
        label.setForeground(warnaTeks);
        label.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return label;
    }

    static JTextField kolomCari(String petunjuk, Runnable saatBerubah) {
        JTextField kolom = new JTextField();
        kolom.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, petunjuk);
        kolom.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new Ikon("search", 16, Tema.SAMAR));
        kolom.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        kolom.setPreferredSize(new Dimension(210, 36));
        kolom.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                saatBerubah.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                saatBerubah.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                saatBerubah.run();
            }
        });
        return kolom;
    }

    static Icon ikon(String nama, int ukuran, Color warna) {
        return new Ikon(nama, ukuran, warna);
    }

    // ---- tabel ----
    static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    static JTable tabel(DefaultTableModel model, int... kolomRataKanan) {
        JTable tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setFillsViewportHeight(true);
        if (tabel.getTableHeader().getDefaultRenderer() instanceof JLabel kepala) {
            kepala.setHorizontalAlignment(SwingConstants.LEADING);
        }
        DefaultTableCellRenderer kanan = new DefaultTableCellRenderer();
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int k : kolomRataKanan) {
            tabel.getColumnModel().getColumn(k).setCellRenderer(kanan);
        }
        return tabel;
    }

    /** Kolom jenis/status digambar sebagai label berwarna. */
    static void labelWarna(JTable tabel, int... kolom) {
        for (int k : kolom) {
            tabel.getColumnModel().getColumn(k).setCellRenderer(new RendererLabel());
        }
    }

    static JScrollPane gulir(JTable tabel) {
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.getViewport().setBackground(Tema.PUTIH);
        return gulir;
    }

    static void lebarKolom(JTable tabel, int... lebar) {
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    /** Renderer sel yang menggambar teks sebagai pil berwarna bila teksnya dikenal. */
    private static final class RendererLabel extends DefaultTableCellRenderer {
        private Color[] warna;

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                       boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, dipilih, false, baris, kolom);
            warna = WARNA_LABEL.get(String.valueOf(nilai));
            if (warna != null) {
                setFont(new Font(Tema.FONT, Font.BOLD, 11));
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (warna == null) {
                super.paintComponent(g);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            FontMetrics fm = g2.getFontMetrics(getFont());
            int lebar = fm.stringWidth(getText()) + 20, tinggi = fm.getHeight() + 4;
            int x = getInsets().left, y = (getHeight() - tinggi) / 2;
            g2.setColor(warna[1]);
            g2.fillRoundRect(x, y, lebar, tinggi, tinggi, tinggi);
            g2.setColor(warna[0]);
            g2.setFont(getFont());
            g2.drawString(getText(), x + 10, y + 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
