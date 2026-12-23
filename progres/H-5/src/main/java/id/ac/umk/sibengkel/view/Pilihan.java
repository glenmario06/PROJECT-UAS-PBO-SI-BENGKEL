package id.ac.umk.sibengkel.view;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

/** Tombol pilihan berdampingan (segmented control), pengganti combo box untuk 2-4 pilihan. */
class Pilihan extends JPanel {
    private static final String GAYA = "arc:6; borderWidth:0; focusWidth:0; innerFocusWidth:0;"
            + "background:#E2E8F0; foreground:#64748B; hoverBackground:#F1F5F9;"
            + "selectedBackground:#FFFFFF; selectedForeground:#0F172A; margin:5,14,5,14; font:bold";

    private final String[] nilai;
    private final List<JToggleButton> tombol = new ArrayList<>();
    private final List<Runnable> pendengar = new ArrayList<>();

    /**
     * @param label teks yang tampil
     * @param nilai nilai yang dikembalikan getNilai(), urutannya sama dengan label
     */
    Pilihan(String[] label, String[] nilai) {
        super(new GridLayout(1, label.length, 3, 0));
        this.nilai = nilai.clone();
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        ButtonGroup grup = new ButtonGroup();
        for (String teks : label) {
            JToggleButton t = new JToggleButton(teks);
            t.putClientProperty(FlatClientProperties.STYLE, GAYA);
            t.addActionListener(e -> pendengar.forEach(Runnable::run));
            grup.add(t);
            tombol.add(t);
            add(t);
        }
        tombol.get(0).setSelected(true);
    }

    String getNilai() {
        for (int i = 0; i < tombol.size(); i++) {
            if (tombol.get(i).isSelected()) {
                return nilai[i];
            }
        }
        return nilai[0];
    }

    void setNilai(String dipilih) {
        for (int i = 0; i < nilai.length; i++) {
            if (nilai[i].equals(dipilih)) {
                tombol.get(i).setSelected(true);
                pendengar.forEach(Runnable::run);
                return;
            }
        }
    }

    void saatBerubah(Runnable aksi) {
        pendengar.add(aksi);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.GARIS);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.dispose();
    }
}
