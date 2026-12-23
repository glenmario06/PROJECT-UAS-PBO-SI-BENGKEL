package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.dao.ItemServisDao;
import id.ac.umk.sibengkel.model.ItemServis;
import id.ac.umk.sibengkel.model.ModelFactory;
import id.ac.umk.sibengkel.util.Format;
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

/** CRUD Data Item Servis (Jasa dan Sparepart). Form hanya membaca input dan memanggil DAO. */
public class FormItemServis extends JPanel {
    private final ItemServisDao itemDao = new ItemServisDao();
    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] {"JASA", "SPAREPART"});
    private final JTextField txtKode = new JTextField(16);
    private final JTextField txtNama = new JTextField(16);
    private final JTextField txtHarga = new JTextField(16);
    private final JTextField txtStok = new JTextField(16);
    private final JTextField txtInfo = new JTextField(16);
    private final JLabel lblInfo = new JLabel();
    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[] {"SEMUA", "JASA", "SPAREPART"});
    private final DefaultTableModel modelTabel = Tampilan.modelTabel(
            "Kode", "Nama", "Jenis", "Harga", "Stok", "Durasi / Merk");
    private final JTable tabel = Tampilan.tabel(modelTabel, 3, 4);

    private List<ItemServis> daftar = List.of();
    private int idTerpilih; // 0 = data baru

    public FormItemServis() {
        setLayout(new BorderLayout(14, 10));
        add(Tampilan.judul("Data Item Servis (Jasa dan Sparepart)"), BorderLayout.NORTH);

        JPanel isian = Tampilan.panelIsian("Isian data");
        Tampilan.isian(isian, 0, new JLabel("Jenis"), cbJenis);
        Tampilan.isian(isian, 1, new JLabel("Kode"), txtKode);
        Tampilan.isian(isian, 2, new JLabel("Nama"), txtNama);
        Tampilan.isian(isian, 3, new JLabel("Harga (Rp)"), txtHarga);
        Tampilan.isian(isian, 4, new JLabel("Stok"), txtStok);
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
        Tampilan.lebarKolom(tabel, 60, 150, 100, 90, 50, 100);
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
            daftar = "SEMUA".equals(filter) ? itemDao.cari(kataKunci) : itemDao.cari(kataKunci, filter);
            modelTabel.setRowCount(0);
            for (ItemServis item : daftar) {
                modelTabel.addRow(new Object[] {
                        item.getKode(), item.getNama(), item.getJenis(),
                        Format.rupiah(item.getHarga()), item.getStok(), item.getInfoKhusus()});
            }
        } catch (SQLException e) {
            tampilGalat(e);
        }
    }

    /** Setter pada model yang menolak nilai kosong atau tidak sah. */
    private ItemServis bacaIsian() throws SQLException {
        ItemServis item = ModelFactory.buatItem((String) cbJenis.getSelectedItem());
        item.setId(idTerpilih);
        item.setKode(txtKode.getText());
        item.setNama(txtNama.getText());
        item.setHarga(Format.angka(txtHarga.getText(), "Harga"));
        item.setStok(Format.angka(txtStok.getText(), "Stok"));
        item.setInfoKhusus(txtInfo.getText());
        if (itemDao.kodeSudahAda(item.getKode(), idTerpilih)) {
            throw new IllegalArgumentException("Kode " + item.getKode() + " sudah dipakai.");
        }
        return item;
    }

    private void simpan() {
        try {
            if (idTerpilih != 0) {
                throw new IllegalArgumentException("Data ini sudah tersimpan. Pakai Ubah, atau Bersihkan dulu.");
            }
            itemDao.simpan(bacaIsian());
            selesai("Data item tersimpan.");
        } catch (SQLException | IllegalArgumentException e) {
            tampilGalat(e);
        }
    }

    private void ubah() {
        try {
            pastikanTerpilih();
            itemDao.ubah(bacaIsian());
            selesai("Data item diubah.");
        } catch (SQLException | IllegalArgumentException e) {
            tampilGalat(e);
        }
    }

    private void hapus() {
        try {
            pastikanTerpilih();
            if (JOptionPane.showConfirmDialog(this, "Hapus " + txtNama.getText() + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                itemDao.hapus(idTerpilih);
                selesai("Data item dihapus.");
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
        ItemServis item = daftar.get(baris);
        idTerpilih = item.getId();
        cbJenis.setSelectedItem(item.getJenis());
        txtKode.setText(item.getKode());
        txtNama.setText(item.getNama());
        txtHarga.setText(String.valueOf(item.getHarga()));
        txtStok.setText(String.valueOf(item.getStok()));
        txtInfo.setText(item.getInfoKhusus());
    }

    private void bersihkan() {
        tabel.clearSelection();
        idTerpilih = 0;
        cbJenis.setSelectedIndex(0);
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("0");
        txtInfo.setText("");
        txtKode.requestFocusInWindow();
    }

    /** Label kolom khas mengikuti jenis yang dipilih. */
    private void sesuaikanJenis() {
        boolean sparepart = "SPAREPART".equals(cbJenis.getSelectedItem());
        lblInfo.setText(sparepart ? "Merk" : "Durasi (menit)");
        txtStok.setEnabled(sparepart);
        if (!sparepart) {
            txtStok.setText("0"); // jasa tidak memiliki stok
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
