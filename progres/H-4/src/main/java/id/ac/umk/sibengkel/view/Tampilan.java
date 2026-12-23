package id.ac.umk.sibengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Komponen tampilan yang dipakai ulang oleh semua form. */
final class Tampilan {
    static final Color UTAMA = new Color(0x1F4E79);
    static final Color REDUP = new Color(0x5F6B7A);

    private Tampilan() {
    }

    static JLabel judul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        label.setForeground(UTAMA);
        return label;
    }

    static JButton tombol(String teks, Runnable aksi) {
        JButton tombol = new JButton(teks);
        tombol.addActionListener(e -> aksi.run());
        return tombol;
    }

    static JButton tombolUtama(String teks, Runnable aksi) {
        JButton tombol = tombol(teks, aksi);
        tombol.setBackground(UTAMA);
        tombol.setForeground(Color.WHITE);
        return tombol;
    }

    static JPanel baris(Component... isi) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        for (Component c : isi) {
            panel.add(c);
        }
        return panel;
    }

    /** Menambah pasangan label dan kolom isian ke panel GridBagLayout. */
    static void isian(JPanel panel, int baris, JLabel label, JComponent kolom) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = baris;
        g.gridx = 0;
        panel.add(label, g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        label.setLabelFor(kolom);
        panel.add(kolom, g);
    }

    static JPanel panelIsian(String judul) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(judul));
        return panel;
    }

    /** Menaruh isian di sisi atas supaya tidak melebar ke bawah. */
    static JPanel rataAtas(JPanel isi, int lebar) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(isi, BorderLayout.NORTH);
        panel.setPreferredSize(new Dimension(lebar, 10));
        return panel;
    }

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
        tabel.setRowHeight(26);
        tabel.setShowHorizontalLines(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer kanan = new DefaultTableCellRenderer();
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int k : kolomRataKanan) {
            tabel.getColumnModel().getColumn(k).setCellRenderer(kanan);
        }
        return tabel;
    }

    static void lebarKolom(JTable tabel, int... lebar) {
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }
}
