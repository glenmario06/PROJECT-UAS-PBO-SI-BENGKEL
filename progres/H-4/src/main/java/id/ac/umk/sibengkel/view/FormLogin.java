package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.dao.PetugasDao;
import id.ac.umk.sibengkel.model.Petugas;
import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class FormLogin extends JFrame {
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final PetugasDao petugasDao = new PetugasDao();

    public FormLogin() {
        super("Login - SIBengkel");
        JPanel isian = Tampilan.panelIsian("Masuk sebagai petugas");
        Tampilan.isian(isian, 0, new JLabel("Username"), txtUsername);
        Tampilan.isian(isian, 1, new JLabel("Password"), txtPassword);

        JButton btnMasuk = Tampilan.tombolUtama("Masuk", this::masuk);
        JPanel bawah = Tampilan.baris(btnMasuk, Tampilan.tombol("Keluar", this::dispose));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        isi.add(Tampilan.judul("Sistem Informasi Bengkel Motor"), BorderLayout.NORTH);
        isi.add(isian, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        getRootPane().setDefaultButton(btnMasuk);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private void masuk() {
        try {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                throw new IllegalArgumentException("Username dan password wajib diisi.");
            }
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                throw new IllegalArgumentException("Username atau password salah.");
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException | IllegalArgumentException e) {
            tampilGalat(e);
        }
    }

    private void tampilGalat(Exception e) {
        if (e instanceof SQLException sql) {
            String pesan = "Terjadi kesalahan database: " + sql.getMessage();
            if (sql.getSQLState() != null && sql.getSQLState().startsWith("08")) {
                pesan = "MySQL tidak terhubung. Pastikan MySQL di XAMPP sudah Start.";
            } else if (sql.getErrorCode() == 1451) {
                pesan = "Data tidak dapat dihapus karena sudah dipakai dalam transaksi.";
            } else if (sql.getErrorCode() == 1062) {
                pesan = "Kode sudah dipakai. Gunakan kode lain.";
            }
            JOptionPane.showMessageDialog(this, pesan, "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }
}
