package id.ac.umk.sibengkel;

import id.ac.umk.sibengkel.view.FormLogin;
import id.ac.umk.sibengkel.view.Tema;
import javax.swing.SwingUtilities;

/** Titik awal aplikasi SIBengkel. */
public class Main {
    public static void main(String[] args) {
        Tema.pasang();
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}
