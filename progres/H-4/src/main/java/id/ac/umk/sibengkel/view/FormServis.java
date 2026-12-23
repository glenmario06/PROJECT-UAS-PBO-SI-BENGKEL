package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.dao.ItemServisDao;
import id.ac.umk.sibengkel.dao.PelangganDao;
import id.ac.umk.sibengkel.model.DetailServis;
import id.ac.umk.sibengkel.model.ItemServis;
import id.ac.umk.sibengkel.model.Pelanggan;
import id.ac.umk.sibengkel.model.Petugas;
import id.ac.umk.sibengkel.model.Servis;
import id.ac.umk.sibengkel.service.ServisService;
import id.ac.umk.sibengkel.util.Format;
import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Form transaksi master-detail: tab servis baru dan tab daftar servis. */
public class FormServis extends JPanel {
    private final Petugas petugas;
    private final ServisService servisService = new ServisService();

    // tab servis baru
    private final JComboBox<Pelanggan> cbPelanggan = new JComboBox<>();
    private final JComboBox<ItemServis> cbItem = new JComboBox<>();
    private final JTextField txtKeluhan = new JTextField(20);
    private final JTextField txtJumlah = new JTextField("1", 5);
    private final JLabel lblAturan = new JLabel(" ");
    private final JLabel lblInfoItem = new JLabel(" ");
    private final JLabel lblTotal = new JLabel();
    private final DefaultTableModel modelDetail = Tampilan.modelTabel(
            "Kode", "Item", "Jenis", "Jumlah", "Harga", "Subtotal");
    private final JTable tabelDetail = Tampilan.tabel(modelDetail, 3, 4, 5);
    private Servis servis = new Servis();

    // tab daftar servis
    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<String> cbStatus = new JComboBox<>(
            new String[] {"SEMUA", Servis.PROSES, Servis.SELESAI, Servis.BATAL});
    private final DefaultTableModel modelDaftar = Tampilan.modelTabel(
            "No. Servis", "Tanggal", "Pelanggan", "Jenis", "Biaya", "Diskon", "Total Bayar", "Status");
    private final JTable tabelDaftar = Tampilan.tabel(modelDaftar, 4, 5, 6);
    private List<Servis> daftarServis = List.of();

    public FormServis(Petugas petugas) {
        this.petugas = petugas;
        setLayout(new BorderLayout(0, 10));
        add(Tampilan.judul("Transaksi Servis"), BorderLayout.NORTH);
        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Servis Baru", panelServisBaru());
        tab.addTab("Daftar Servis", panelDaftar());
        add(tab, BorderLayout.CENTER);

        cbPelanggan.addActionListener(e -> gantiPelanggan());
        cbItem.addActionListener(e -> tampilkanInfoItem());
        mulaiBaru();
        muatDaftar();
    }

    private JPanel panelServisBaru() {
        JPanel isian = Tampilan.panelIsian("Header dan item servis");
        Tampilan.isian(isian, 0, new JLabel("Pelanggan"), cbPelanggan);
        Tampilan.isian(isian, 1, new JLabel(""), lblAturan);
        Tampilan.isian(isian, 2, new JLabel("Keluhan"), txtKeluhan);
        Tampilan.isian(isian, 3, new JLabel("Item"), cbItem);
        Tampilan.isian(isian, 4, new JLabel(""), lblInfoItem);
        Tampilan.isian(isian, 5, new JLabel("Jumlah"), txtJumlah);
        lblAturan.setForeground(Tampilan.REDUP);
        lblInfoItem.setForeground(Tampilan.REDUP);

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.add(isian, BorderLayout.NORTH);
        kiri.add(Tampilan.baris(
                Tampilan.tombol("Tambah Item", this::tambahItem),
                Tampilan.tombol("Hapus Item", this::hapusItem)), BorderLayout.CENTER);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 14f));
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblTotal, BorderLayout.NORTH);
        bawah.add(Tampilan.baris(
                Tampilan.tombol("Bersihkan", this::mulaiBaru),
                Tampilan.tombolUtama("Simpan Servis", this::simpan)), BorderLayout.EAST);

        Tampilan.lebarKolom(tabelDetail, 55, 130, 95, 55, 85, 95);
        JPanel kanan = new JPanel(new BorderLayout(0, 6));
        kanan.add(new JScrollPane(tabelDetail), BorderLayout.CENTER);
        kanan.add(bawah, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));
        panel.add(Tampilan.rataAtas(kiri, 370), BorderLayout.WEST);
        panel.add(kanan, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelDaftar() {
        Tampilan.lebarKolom(tabelDaftar, 140, 80, 130, 75, 90, 80, 95, 70);
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));
        panel.add(Tampilan.baris(new JLabel("Cari no. servis/nama"), txtCari, cbStatus,
                Tampilan.tombol("Cari", this::muatDaftar)), BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelDaftar), BorderLayout.CENTER);
        panel.add(Tampilan.baris(
                Tampilan.tombolUtama("Tandai Selesai", this::selesaikan),
                Tampilan.tombol("Batalkan Servis", this::batalkan)), BorderLayout.SOUTH);
        txtCari.addActionListener(e -> muatDaftar());
        cbStatus.addActionListener(e -> muatDaftar());
        return panel;
    }

    // ---- servis baru ----
    private void mulaiBaru() {
        try {
            servis = new Servis();
            servis.setPetugas(petugas);
            cbPelanggan.removeAllItems();
            for (Pelanggan p : new PelangganDao().cariSemua()) {
                cbPelanggan.addItem(p);
            }
            cbItem.removeAllItems();
            for (ItemServis item : new ItemServisDao().cariSemua()) {
                cbItem.addItem(item);
            }
            txtKeluhan.setText("");
            txtJumlah.setText("1");
            segarkanDetail();
        } catch (SQLException e) {
            tampilGalat(e);
        }
    }

    private void gantiPelanggan() {
        Pelanggan p = (Pelanggan) cbPelanggan.getSelectedItem();
        if (p != null) {
            servis.setPelanggan(p);
            lblAturan.setText("Maks. " + p.getBatasItem() + " item, garansi " + p.getLamaGaransi() + " hari");
            segarkanDetail();
        }
    }

    private void tampilkanInfoItem() {
        ItemServis item = (ItemServis) cbItem.getSelectedItem();
        if (item != null) {
            String stok = item.getPemakaianStok(1) > 0 ? ", stok " + item.getStok() : "";
            lblInfoItem.setText("Biaya " + Format.rupiah(item.hitungBiaya(1)) + " per unit" + stok);
        }
    }

    private void tambahItem() {
        try {
            servis.tambahDetail((ItemServis) cbItem.getSelectedItem(),
                    Format.angka(txtJumlah.getText(), "Jumlah"));
            txtJumlah.setText("1");
            segarkanDetail();
        } catch (IllegalArgumentException e) {
            tampilGalat(e);
        }
    }

    private void hapusItem() {
        int baris = tabelDetail.getSelectedRow();
        if (baris < 0) {
            tampilGalat(new IllegalArgumentException("Pilih dulu item pada tabel."));
            return;
        }
        servis.hapusDetail(baris);
        segarkanDetail();
    }

    private void simpan() {
        try {
            servis.setKeluhan(txtKeluhan.getText());
            servisService.simpan(servis);
            String nomor = servis.getNoServis();
            mulaiBaru();
            muatDaftar();
            JOptionPane.showMessageDialog(this, "Servis tersimpan dengan nomor " + nomor + ".");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            tampilGalat(e);
        }
    }

    private void segarkanDetail() {
        modelDetail.setRowCount(0);
        for (DetailServis d : servis.getDaftarDetail()) {
            modelDetail.addRow(new Object[] {d.getItem().getKode(), d.getItem().getNama(),
                    d.getItem().getJenis(), d.getJumlah(), Format.rupiah(d.getHarga()),
                    Format.rupiah(d.getSubtotal())});
        }
        lblTotal.setText("Biaya " + Format.rupiah(servis.getTotalBiaya()) + "  -  Diskon "
                + Format.rupiah(servis.getDiskon()) + "  =  " + Format.rupiah(servis.getTotalBayar()));
    }

    // ---- daftar servis ----
    private void muatDaftar() {
        try {
            String status = (String) cbStatus.getSelectedItem();
            daftarServis = servisService.cari(txtCari.getText().trim(), "SEMUA".equals(status) ? "" : status);
            modelDaftar.setRowCount(0);
            for (Servis s : daftarServis) {
                modelDaftar.addRow(new Object[] {s.getNoServis(), Format.tanggal(s.getTanggal()),
                        s.getPelanggan().getNama(), s.getPelanggan().getJenis(),
                        Format.rupiah(s.getTotalBiaya()), Format.rupiah(s.getDiskon()),
                        Format.rupiah(s.getTotalBayar()), s.getStatus()});
            }
        } catch (SQLException e) {
            tampilGalat(e);
        }
    }

    private Servis servisTerpilih() {
        int baris = tabelDaftar.getSelectedRow();
        if (baris < 0) {
            throw new IllegalArgumentException("Pilih dulu servis pada tabel.");
        }
        return daftarServis.get(baris);
    }

    private void selesaikan() {
        try {
            Servis s = servisTerpilih();
            servisService.selesaikan(s);
            muatDaftar();
            JOptionPane.showMessageDialog(this, "Servis " + s.getNoServis() + " selesai.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            tampilGalat(e);
        }
    }

    private void batalkan() {
        try {
            Servis s = servisTerpilih();
            if (JOptionPane.showConfirmDialog(this, "Batalkan servis " + s.getNoServis() + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                servisService.batalkan(s);
                mulaiBaru(); // stok pada pilihan item ikut diperbarui
                muatDaftar();
                JOptionPane.showMessageDialog(this, "Servis dibatalkan dan stok dikembalikan.");
            }
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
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
