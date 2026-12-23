package id.ac.umk.sibengkel.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Panel putih bersudut bulat dengan judul opsional, seperti kartu pada desain Figma. */
class Kartu extends JPanel {
    private final JPanel kepala = Tampilan.bening(new BorderLayout(12, 0));
    private final JLabel lblSub = new JLabel();
    private Color warnaLatar = Tema.PUTIH;

    /** Kartu tanpa judul. */
    Kartu() {
        this(null, null, null);
    }

    Kartu(String judul, String sub) {
        this(judul, sub, null);
    }

    /** @param ikon gelembung ikon di kiri judul, boleh null */
    Kartu(String judul, String sub, JComponent ikon) {
        super(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 22, 20));
        if (judul != null) {
            JPanel teks = Tampilan.bening(new BorderLayout(0, 2));
            teks.add(Tampilan.teks(judul, 16f, Font.BOLD, Tema.TEKS), BorderLayout.NORTH);
            lblSub.setText(sub == null ? "" : sub);
            lblSub.setFont(lblSub.getFont().deriveFont(12f));
            lblSub.setForeground(Tema.REDUP);
            teks.add(lblSub, BorderLayout.CENTER);
            if (ikon != null) {
                kepala.add(ikon, BorderLayout.WEST);
            }
            kepala.add(teks, BorderLayout.CENTER);
            add(kepala, BorderLayout.NORTH);
        }
    }

    /** Komponen di sisi kanan judul, misalnya tombol. */
    void setKananJudul(Component komponen) {
        kepala.add(komponen, BorderLayout.EAST);
    }

    void setSub(String sub) {
        lblSub.setText(sub);
    }

    void setWarnaLatar(Color warna) {
        warnaLatar = warna;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setColor(new Color(15, 23, 42, 10)); // bayangan tipis
        g2.fillRoundRect(0, 2, w, h - 2, 14, 14);
        g2.setColor(warnaLatar);
        g2.fillRoundRect(0, 0, w - 1, h - 3, 12, 12);
        g2.setColor(Tema.GARIS);
        g2.drawRoundRect(0, 0, w - 1, h - 3, 12, 12);
        g2.dispose();
    }
}
