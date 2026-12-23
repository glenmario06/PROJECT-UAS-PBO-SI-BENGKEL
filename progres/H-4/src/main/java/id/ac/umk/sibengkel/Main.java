package id.ac.umk.sibengkel;

import com.formdev.flatlaf.FlatLightLaf;
import id.ac.umk.sibengkel.view.FormLogin;
import javax.swing.SwingUtilities;

/** Titik awal aplikasi SIBengkel. */
public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}
