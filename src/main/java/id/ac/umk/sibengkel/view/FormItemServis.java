package id.ac.umk.sibengkel.view;

import com.formdev.flatlaf.FlatClientProperties;
import id.ac.umk.sibengkel.dao.DashboardDao;
import id.ac.umk.sibengkel.dao.ItemServisDao;
import id.ac.umk.sibengkel.model.ItemServis;
import id.ac.umk.sibengkel.model.ModelFactory;
import id.ac.umk.sibengkel.util.Format;
import id.ac.umk.sibengkel.util.Pesan;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** CRUD Data Item Servis (Jasa dan Sparepart). Form hanya membaca input dan memanggil DAO. */
public class FormItemServis extends JPanel {
    private final ItemServisDao itemDao = new ItemServisDao();
    private final Pilihan cbJenis = new Pilihan(new String[] {"Jasa", "Sparepart"}, new String[] {"JASA", "SPAREPART"});
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtInfo = new JTextField();
    private final JLabel lblInfo = new JLabel();
    private final JTextField txtCari = Tampilan.kolomCari("Cari kode atau nama...", this::muatData);
    private final Pilihan cbFilter = new Pilihan(new String[] {"Semua", "Jasa", "Sparepart"},
            new String[] {"SEMUA", "JASA", "SPAREPART"});
    private final JLabel lblJumlah = Tampilan.keterangan("");
    private final DefaultTableModel modelTabel = Tampilan.modelTabel(
            "Kode", "Nama", "Jenis", "Harga", "Stok", "Durasi / Merk");
    private final JTable tabel = Tampilan.tabel(modelTabel, 3);

    private List<ItemServis> daftar = List.of();
    private int idTerpilih; // 0 = data baru

    public FormItemServis() {
        super(new BorderLayout(20, 0));
        setOpaque(false);
        txtKode.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "JS005 / SP006");
        txtNama.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nama jasa atau sparepart");
        txtHarga.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "50000");

        Kartu form = new Kartu("Form Item Servis", "Jasa tidak memiliki stok");
        JPanel tombol = Tampilan.bening(new GridLayout(2, 2, 8, 8));
        tombol.add(Tampilan.tombolUtama("Simpan", this::simpan));
        tombol.add(Tampilan.tombol("Ubah", this::ubah));
        tombol.add(Tampilan.tombolBahaya("Hapus", this::hapus));
        tombol.add(Tampilan.tombol("Bersihkan", this::bersihkan));
        form.add(Tampilan.tumpuk(14,
                Tampilan.isian("Jenis item", cbJenis),
                Tampilan.isian("Kode", txtKode),
                Tampilan.isian("Nama", txtNama),
                Tampilan.sejajar(12, Tampilan.isian("Harga (Rp)", txtHarga), Tampilan.isian("Stok", txtStok)),
                Tampilan.isian(lblInfo, txtInfo),
                Tampilan.garis(),
                tombol), BorderLayout.CENTER);
        form.setPreferredSize(new Dimension(300, 0));
        add(form, BorderLayout.WEST);

        Kartu daftarKartu = new Kartu("Daftar", null);
        daftarKartu.setKananJudul(Tampilan.baris(txtCari, cbFilter));
        JPanel bawah = Tampilan.bening(new BorderLayout(0, 10));
        Tampilan.lebarKolom(tabel, 75, 170, 110, 100, 60, 110);
        Tampilan.labelWarna(tabel, 2);
        tabel.getColumnModel().getColumn(4).setCellRenderer(new RendererStok());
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
            daftar = "SEMUA".equals(filter) ? itemDao.cari(kataKunci) : itemDao.cari(kataKunci, filter);
            modelTabel.setRowCount(0);
            for (ItemServis item : daftar) {
                boolean sparepart = item.getPemakaianStok(1) > 0;
                modelTabel.addRow(new Object[] {
                        item.getKode(), item.getNama(), item.getJenis(),
                        Format.rupiah(item.getHarga()), sparepart ? item.getStok() : "-", item.getInfoKhusus()});
            }
            lblJumlah.setText("Menampilkan " + daftar.size() + " item  -  stok merah berarti di bawah "
                    + DashboardDao.STOK_MINIMUM);
        } catch (SQLException e) {
            Pesan.galat(this, e);
        }
    }

    /** Setter pada model yang menolak nilai kosong atau tidak sah. */
    private ItemServis bacaIsian() throws SQLException {
        ItemServis item = ModelFactory.buatItem(cbJenis.getNilai());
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
            Pesan.galat(this, e);
        }
    }

    private void ubah() {
        try {
            pastikanTerpilih();
            itemDao.ubah(bacaIsian());
            selesai("Data item diubah.");
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.galat(this, e);
        }
    }

    private void hapus() {
        try {
            pastikanTerpilih();
            if (Pesan.konfirmasi(this, "Hapus " + txtNama.getText() + "?")) {
                itemDao.hapus(idTerpilih);
                selesai("Data item dihapus.");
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
        ItemServis item = daftar.get(baris);
        idTerpilih = item.getId();
        cbJenis.setNilai(item.getJenis());
        txtKode.setText(item.getKode());
        txtNama.setText(item.getNama());
        txtHarga.setText(String.valueOf(item.getHarga()));
        txtStok.setText(String.valueOf(item.getStok()));
        txtInfo.setText(item.getInfoKhusus());
    }

    private void bersihkan() {
        tabel.clearSelection();
        idTerpilih = 0;
        cbJenis.setNilai("JASA");
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("0");
        txtInfo.setText("");
        txtKode.requestFocusInWindow();
    }

    /** Label kolom khas mengikuti jenis yang dipilih. */
    private void sesuaikanJenis() {
        boolean sparepart = "SPAREPART".equals(cbJenis.getNilai());
        lblInfo.setText(sparepart ? "Merk" : "Durasi (menit)");
        txtInfo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, sparepart ? "Aspira" : "60");
        txtStok.setEnabled(sparepart);
        if (!sparepart) {
            txtStok.setText("0"); // jasa tidak memiliki stok
        }
    }

    /** Stok rata kanan, merah tebal bila menipis. */
    private static final class RendererStok extends DefaultTableCellRenderer {
        RendererStok() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                       boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, dipilih, false, baris, kolom);
            boolean menipis = nilai instanceof Integer stok && stok < DashboardDao.STOK_MINIMUM;
            setForeground(menipis ? Tema.MERAH : Tema.TEKS);
            setFont(getFont().deriveFont(menipis ? Font.BOLD : Font.PLAIN));
            return this;
        }
    }
}
