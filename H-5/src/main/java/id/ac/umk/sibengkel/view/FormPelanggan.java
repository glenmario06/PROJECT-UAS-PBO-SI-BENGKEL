package id.ac.umk.sibengkel.view;

import com.formdev.flatlaf.FlatClientProperties;
import id.ac.umk.sibengkel.dao.PelangganDao;
import id.ac.umk.sibengkel.model.ModelFactory;
import id.ac.umk.sibengkel.model.Pelanggan;
import id.ac.umk.sibengkel.util.Pesan;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** CRUD Data Pelanggan. Form hanya membaca input dan memanggil DAO. */
public class FormPelanggan extends JPanel {
    private final PelangganDao pelangganDao = new PelangganDao();
    private final Pilihan cbJenis = new Pilihan(new String[] {"Reguler", "Member"}, new String[] {"REGULER", "MEMBER"});
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtNoPolisi = new JTextField();
    private final JTextField txtInfo = new JTextField();
    private final JLabel lblInfo = new JLabel();
    private final JTextField txtCari = Tampilan.kolomCari("Cari kode atau nama...", this::muatData);
    private final Pilihan cbFilter = new Pilihan(new String[] {"Semua", "Reguler", "Member"},
            new String[] {"SEMUA", "REGULER", "MEMBER"});
    private final JLabel lblJumlah = Tampilan.keterangan("");
    private final DefaultTableModel modelTabel = Tampilan.modelTabel(
            "Kode", "Nama", "No. HP", "No. Polisi", "Jenis", "Alamat / No. member");
    private final JTable tabel = Tampilan.tabel(modelTabel);

    private List<Pelanggan> daftar = List.of();
    private int idTerpilih; // 0 = data baru

    public FormPelanggan() {
        super(new BorderLayout(20, 0));
        setOpaque(false);
        txtKode.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "PLG006");
        txtNama.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nama lengkap");
        txtNoHp.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "08xxxxxxxxxx");
        txtNoPolisi.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "K 1234 AB");

        Kartu form = new Kartu("Form Pelanggan", "Pilih baris tabel untuk mengubah");
        JPanel tombol = Tampilan.bening(new GridLayout(2, 2, 8, 8));
        tombol.add(Tampilan.tombolUtama("Simpan", this::simpan));
        tombol.add(Tampilan.tombol("Ubah", this::ubah));
        tombol.add(Tampilan.tombolBahaya("Hapus", this::hapus));
        tombol.add(Tampilan.tombol("Bersihkan", this::bersihkan));
        form.add(Tampilan.tumpuk(14,
                Tampilan.isian("Jenis pelanggan", cbJenis),
                Tampilan.isian("Kode", txtKode),
                Tampilan.isian("Nama", txtNama),
                Tampilan.sejajar(12, Tampilan.isian("No. HP", txtNoHp), Tampilan.isian("No. polisi", txtNoPolisi)),
                Tampilan.isian(lblInfo, txtInfo),
                Tampilan.garis(),
                tombol), BorderLayout.CENTER);
        form.setPreferredSize(new Dimension(300, 0));
        add(form, BorderLayout.WEST);

        Kartu daftarKartu = new Kartu("Daftar", null);
        daftarKartu.setKananJudul(Tampilan.baris(txtCari, cbFilter));
        JPanel bawah = Tampilan.bening(new BorderLayout(0, 10));
        Tampilan.lebarKolom(tabel, 80, 130, 125, 95, 95, 150);
        Tampilan.labelWarna(tabel, 4);
        bawah.add(Tampilan.gulir(tabel), BorderLayout.CENTER);
        bawah.add(lblJumlah, BorderLayout.SOUTH);
        daftarKartu.add(bawah, BorderLayout.CENTER);
        add(daftarKartu, BorderLayout.CENTER);

        cbFilter.saatBerubah(this::muatData);
        cbJenis.saatBerubah(this::sesuaikanJenis);
        tabel.getSelectionModel().addListSelectionListener(e -> tampilkanPilihan());
        sesuaikanJenis();
        muatData();
    }

    private void muatData() {
        try {
            String filter = cbFilter.getNilai();
            String kataKunci = txtCari.getText().trim();
            daftar = "SEMUA".equals(filter) ? pelangganDao.cari(kataKunci) : pelangganDao.cari(kataKunci, filter);
            modelTabel.setRowCount(0);
            for (Pelanggan pelanggan : daftar) {
                modelTabel.addRow(new Object[] {
                        pelanggan.getKode(), pelanggan.getNama(), pelanggan.getNoHp(),
                        pelanggan.getNoPolisi(), pelanggan.getJenis(), pelanggan.getInfoKhusus()});
            }
            lblJumlah.setText("Menampilkan " + daftar.size() + " pelanggan");
        } catch (SQLException e) {
            Pesan.galat(this, e);
        }
    }

    /** Setter pada model yang menolak nilai kosong atau tidak sah. */
    private Pelanggan bacaIsian() throws SQLException {
        Pelanggan pelanggan = ModelFactory.buatPelanggan(cbJenis.getNilai());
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
            Pesan.galat(this, e);
        }
    }

    private void ubah() {
        try {
            pastikanTerpilih();
            pelangganDao.ubah(bacaIsian());
            selesai("Data pelanggan diubah.");
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.galat(this, e);
        }
    }

    private void hapus() {
        try {
            pastikanTerpilih();
            if (Pesan.konfirmasi(this, "Hapus " + txtNama.getText() + "?")) {
                pelangganDao.hapus(idTerpilih);
                selesai("Data pelanggan dihapus.");
            }
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.galat(this, e);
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
        Pesan.info(this, pesan);
    }

    private void tampilkanPilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        Pelanggan pelanggan = daftar.get(baris);
        idTerpilih = pelanggan.getId();
        cbJenis.setNilai(pelanggan.getJenis());
        txtKode.setText(pelanggan.getKode());
        txtNama.setText(pelanggan.getNama());
        txtNoHp.setText(pelanggan.getNoHp());
        txtNoPolisi.setText(pelanggan.getNoPolisi());
        txtInfo.setText(pelanggan.getInfoKhusus());
    }

    private void bersihkan() {
        tabel.clearSelection();
        idTerpilih = 0;
        cbJenis.setNilai("REGULER");
        txtKode.setText("");
        txtNama.setText("");
        txtNoHp.setText("");
        txtNoPolisi.setText("");
        txtInfo.setText("");
        txtKode.requestFocusInWindow();
    }

    /** Label kolom khas mengikuti jenis yang dipilih. */
    private void sesuaikanJenis() {
        boolean member = "MEMBER".equals(cbJenis.getNilai());
        lblInfo.setText(member ? "No. member" : "Alamat");
        txtInfo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, member ? "MBR-003" : "Alamat rumah");
    }
}
