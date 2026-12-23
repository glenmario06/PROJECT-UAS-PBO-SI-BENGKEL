package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.dao.PelangganDao;
import id.ac.umk.sibengkel.model.Pelanggan;
import id.ac.umk.sibengkel.model.ModelFactory;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** CRUD Data Pelanggan. Form hanya membaca input dan memanggil DAO. */
public class FormPelanggan extends JPanel {
    private final PelangganDao pelangganDao = new PelangganDao();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] {"REGULER", "MEMBER"});
    private final JTextField txtKode = new JTextField(16);
    private final JTextField txtNama = new JTextField(16);
    private final JTextField txtNoHp = new JTextField(16);
    private final JTextField txtNoPolisi = new JTextField(16);
    private final JTextField txtInfo = new JTextField(16);
    private final JLabel lblInfo = new JLabel();
    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[] {"SEMUA", "REGULER", "MEMBER"});
    private final DefaultTableModel modelTabel = Tampilan.modelTabel(
            "Kode", "Nama", "No. HP", "No. Polisi", "Jenis", "Alamat/No. member");
    private final JTable tabel = Tampilan.tabel(modelTabel);

    private List<Pelanggan> daftar = List.of();
    private int idTerpilih; // 0 = data baru

    public FormPelanggan() {
        setLayout(new BorderLayout(14, 10));
        add(Tampilan.judul("Data Pelanggan"), BorderLayout.NORTH);

        JPanel isian = Tampilan.panelIsian("Isian data");
        Tampilan.isian(isian, 0, new JLabel("Jenis"), cbJenis);
        Tampilan.isian(isian, 1, new JLabel("Kode"), txtKode);
        Tampilan.isian(isian, 2, new JLabel("Nama"), txtNama);
        Tampilan.isian(isian, 3, new JLabel("No. HP"), txtNoHp);
        Tampilan.isian(isian, 4, new JLabel("No. polisi"), txtNoPolisi);
        Tampilan.isian(isian, 5, lblInfo, txtInfo);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.add(isian, BorderLayout.NORTH);
        kiri.add(Tampilan.baris(
                Tampilan.tombolUtama("Simpan", this::simpan),
                Tampilan.tombol("Ubah", this::ubah),
                Tampilan.tombol("Hapus", this::hapus),
                Tampilan.tombol("Bersihkan", this::bersihkan)), BorderLayout.CENTER);
        add(Tampilan.rataAtas(kiri, 375), BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout(0, 6));
        kanan.add(Tampilan.baris(new JLabel("Cari kode/nama"), txtCari, cbFilter,
                Tampilan.tombol("Cari", this::muatData)), BorderLayout.NORTH);
        txtCari.addActionListener(e -> muatData());
        cbFilter.addActionListener(e -> muatData());
        Tampilan.lebarKolom(tabel, 58, 105, 105, 85, 72, 135);
        kanan.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(kanan, BorderLayout.CENTER);

        cbJenis.addActionListener(e -> sesuaikanJenis());
        tabel.getSelectionModel().addListSelectionListener(e -> tampilkanPilihan());
        sesuaikanJenis();
        muatData();
    }

    private void muatData() {
        try {
            String filter = (String) cbFilter.getSelectedItem();
            String kataKunci = txtCari.getText().trim();
            daftar = "SEMUA".equals(filter) ? pelangganDao.cari(kataKunci) : pelangganDao.cari(kataKunci, filter);
            modelTabel.setRowCount(0);
            for (Pelanggan pelanggan : daftar) {
                modelTabel.addRow(new Object[] {
                        pelanggan.getKode(), pelanggan.getNama(), pelanggan.getNoHp(),
                        pelanggan.getNoPolisi(), pelanggan.getJenis(), pelanggan.getInfoKhusus()});
            }
        } catch (SQLException e) {
            tampilGalat(e);
        }
    }

    /** Setter pada model yang menolak nilai kosong atau tidak sah. */
    private Pelanggan bacaIsian() throws SQLException {
        Pelanggan pelanggan = ModelFactory.buatPelanggan((String) cbJenis.getSelectedItem());
        pelanggan.setId(idTerpilih);
        pelanggan.setKode(txtKode.getText());
        pelanggan.setNama(txtNama.getText());
        pelanggan.setNoHp(txtNoHp.getText());
        pelanggan.setNoPolisi(txtNoPolisi.getText());
        pelanggan.setInfoKhusus(txtInfo.getText());
        if (pelangganDao.kodeSudahAda(pelanggan.getKode(), idTerpilih)) {
            throw new IllegalArgumentException("Kode " + pelanggan.getKode() + " sudah dipakai.");
        }
        return pelanggan;
    }

    private void simpan() {
        try {
            if (idTerpilih != 0) {
                throw new IllegalArgumentException("Data ini sudah tersimpan. Pakai Ubah, atau Bersihkan dulu.");
            }
            pelangganDao.simpan(bacaIsian());
            selesai("Data pelanggan tersimpan.");
        } catch (SQLException | IllegalArgumentException e) {
            tampilGalat(e);
        }
    }

    private void ubah() {
        try {
            pastikanTerpilih();
            pelangganDao.ubah(bacaIsian());
            selesai("Data pelanggan diubah.");
        } catch (SQLException | IllegalArgumentException e) {
            tampilGalat(e);
        }
    }

    private void hapus() {
        try {
            pastikanTerpilih();
            if (JOptionPane.showConfirmDialog(this, "Hapus " + txtNama.getText() + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                pelangganDao.hapus(idTerpilih);
                selesai("Data pelanggan dihapus.");
            }
        } catch (SQLException | IllegalArgumentException e) {
            tampilGalat(e);
        }
    }

    private void pastikanTerpilih() {
        if (idTerpilih == 0) {
            throw new IllegalArgumentException("Pilih dulu data pada tabel.");
        }
    }

    private void selesai(String pesan) {
        bersihkan();
        muatData();
        JOptionPane.showMessageDialog(this, pesan);
    }

    private void tampilkanPilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        Pelanggan pelanggan = daftar.get(baris);
        idTerpilih = pelanggan.getId();
        cbJenis.setSelectedItem(pelanggan.getJenis());
        txtKode.setText(pelanggan.getKode());
        txtNama.setText(pelanggan.getNama());
        txtNoHp.setText(pelanggan.getNoHp());
        txtNoPolisi.setText(pelanggan.getNoPolisi());
        txtInfo.setText(pelanggan.getInfoKhusus());
    }

    private void bersihkan() {
        tabel.clearSelection();
        idTerpilih = 0;
        cbJenis.setSelectedIndex(0);
        txtKode.setText("");
        txtNama.setText("");
        txtNoHp.setText("");
        txtNoPolisi.setText("");
        txtInfo.setText("");
        txtKode.requestFocusInWindow();
    }

    /** Label kolom khas mengikuti jenis yang dipilih. */
    private void sesuaikanJenis() {
        lblInfo.setText("MEMBER".equals(cbJenis.getSelectedItem()) ? "No. member" : "Alamat");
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
