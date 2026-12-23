package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.dao.ItemServisDao;
import id.ac.umk.sibengkel.dao.PelangganDao;
import id.ac.umk.sibengkel.model.DetailServis;
import id.ac.umk.sibengkel.model.ItemServis;
import id.ac.umk.sibengkel.model.Pelanggan;
import id.ac.umk.sibengkel.model.Petugas;
import id.ac.umk.sibengkel.model.Servis;
import id.ac.umk.sibengkel.service.LaporanService;
import id.ac.umk.sibengkel.service.ServisService;
import id.ac.umk.sibengkel.util.Format;
import id.ac.umk.sibengkel.util.Pesan;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
    private final JTextField txtKeluhan = new JTextField();
    private final JTextField txtJumlah = new JTextField("1");
    private final JLabel lblAturan = new JLabel(" ");
    private final JLabel lblInfoItem = new JLabel(" ");
    private final JLabel lblBiaya = new JLabel();
    private final JLabel lblDiskon = new JLabel();
    private final JLabel lblTotal = new JLabel();
    private final DefaultTableModel modelDetail = Tampilan.modelTabel(
            "Kode", "Item", "Jenis", "Jumlah", "Harga", "Subtotal");
    private final JTable tabelDetail = Tampilan.tabel(modelDetail, 3, 4, 5);
    private Servis servis = new Servis();

    // tab daftar servis
    private final JTextField txtCari = Tampilan.kolomCari("Cari no. servis atau nama...", this::muatDaftar);
    private final Pilihan cbStatus = new Pilihan(new String[] {"Semua", "Proses", "Selesai", "Batal"},
            new String[] {"SEMUA", Servis.PROSES, Servis.SELESAI, Servis.BATAL});
    private final DefaultTableModel modelDaftar = Tampilan.modelTabel(
            "No. Servis", "Tanggal", "Pelanggan", "Jenis", "Biaya", "Diskon", "Total Bayar", "Status");
    private final JTable tabelDaftar = Tampilan.tabel(modelDaftar, 4, 5, 6);
    private List<Servis> daftarServis = List.of();

    public FormServis(Petugas petugas) {
        super(new BorderLayout());
        this.petugas = petugas;
        setOpaque(false);
        JTabbedPane tab = new JTabbedPane();
        tab.putClientProperty(FlatClientProperties.STYLE, "tabType:underlined; tabInsets:4,16,4,16;"
                + "underlineColor:#F97316; inactiveUnderlineColor:#E2E8F0; selectedForeground:#F97316;"
                + "foreground:#64748B; hoverForeground:#0F172A; font:bold +1; contentSeparatorHeight:1");
        tab.addTab("Servis Baru", panelServisBaru());
        tab.addTab("Daftar Servis", panelDaftar());
        tab.setOpaque(false);
        add(tab, BorderLayout.CENTER);

        cbPelanggan.addActionListener(e -> gantiPelanggan());
        cbItem.addActionListener(e -> tampilkanInfoItem());
        mulaiBaru();
        muatDaftar();
    }

    private JPanel panelServisBaru() {
        txtKeluhan.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: mesin brebet, rem bunyi");
        lblInfoItem.setFont(lblInfoItem.getFont().deriveFont(12f));
        lblInfoItem.setForeground(Tema.REDUP);
        JPanel barisJumlah = Tampilan.bening(new BorderLayout(8, 0));
        txtJumlah.setPreferredSize(new Dimension(70, 36));
        barisJumlah.add(txtJumlah, BorderLayout.WEST);
        barisJumlah.add(Tampilan.tombolUtama("+ Tambah", this::tambahItem), BorderLayout.CENTER);

        Kartu kiri = new Kartu("Data Servis", "Header transaksi dan item");
        kiri.add(Tampilan.tumpuk(12,
                Tampilan.isian("Pelanggan", cbPelanggan),
                Tampilan.kotakInfo(lblAturan),
                Tampilan.isian("Keluhan", txtKeluhan),
                Tampilan.garis(),
                Tampilan.teks("Tambah Item", 14f, Font.BOLD, Tema.TEKS),
                Tampilan.isian("Item", cbItem),
                lblInfoItem,
                Tampilan.isian("Jumlah", barisJumlah)), BorderLayout.CENTER);
        kiri.setPreferredSize(new Dimension(310, 0));

        Kartu detail = new Kartu("Detail Servis", "Sparepart sudah termasuk ongkos pasang");
        detail.setKananJudul(Tampilan.baris(Tampilan.tombolBahaya("Hapus Item", this::hapusItem)));
        Tampilan.lebarKolom(tabelDetail, 70, 160, 110, 70, 95, 105);
        Tampilan.labelWarna(tabelDetail, 2);
        detail.add(Tampilan.gulir(tabelDetail), BorderLayout.CENTER);

        lblBiaya.setFont(new Font(Tema.FONT, Font.BOLD, 14));
        lblDiskon.setFont(new Font(Tema.FONT, Font.BOLD, 14));
        lblDiskon.setForeground(Tema.HIJAU);
        lblTotal.setFont(new Font(Tema.FONT, Font.BOLD, 24));
        lblTotal.setForeground(Tema.ORANYE);
        JPanel angka = Tampilan.bening(new GridLayout(2, 2, 20, 4));
        angka.add(Tampilan.keterangan("Total biaya"));
        angka.add(Tampilan.keterangan("Diskon member"));
        angka.add(lblBiaya);
        angka.add(lblDiskon);
        JPanel total = Tampilan.bening(new BorderLayout(0, 2));
        total.add(Tampilan.keterangan("Total bayar"), BorderLayout.NORTH);
        total.add(lblTotal, BorderLayout.CENTER);
        JPanel kiriRingkas = Tampilan.bening(new BorderLayout(24, 0));
        kiriRingkas.add(angka, BorderLayout.WEST);
        kiriRingkas.add(total, BorderLayout.CENTER);
        JPanel tombol = Tampilan.bening(new GridLayout(2, 1, 0, 8));
        tombol.add(Tampilan.tombolUtama("Simpan Servis", this::simpan));
        tombol.add(Tampilan.tombol("Bersihkan", this::mulaiBaru));
        Kartu ringkasan = new Kartu();
        JPanel isiRingkas = Tampilan.bening(new BorderLayout(16, 0));
        isiRingkas.add(kiriRingkas, BorderLayout.CENTER);
        JPanel tengah = Tampilan.bening(new java.awt.GridBagLayout());
        tengah.add(tombol);
        isiRingkas.add(tengah, BorderLayout.EAST);
        ringkasan.add(isiRingkas, BorderLayout.CENTER);

        JPanel kanan = Tampilan.bening(new BorderLayout(0, 16));
        kanan.add(detail, BorderLayout.CENTER);
        kanan.add(ringkasan, BorderLayout.SOUTH);

        JPanel panel = Tampilan.bening(new BorderLayout(20, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        panel.add(kiri, BorderLayout.WEST);
        panel.add(kanan, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelDaftar() {
        Tampilan.lebarKolom(tabelDaftar, 150, 90, 140, 85, 95, 85, 105, 85);
        Tampilan.labelWarna(tabelDaftar, 3, 7);
        Kartu kartu = new Kartu("Daftar Servis", "Pilih satu baris, lalu pakai tombol di bawah");
        kartu.setKananJudul(Tampilan.baris(txtCari, cbStatus));
        JPanel isi = Tampilan.bening(new BorderLayout(0, 12));
        isi.add(Tampilan.gulir(tabelDaftar), BorderLayout.CENTER);
        isi.add(Tampilan.baris(
                Tampilan.tombolUtama("Tandai Selesai", this::selesaikan),
                Tampilan.tombolBahaya("Batalkan Servis", this::batalkan),
                Tampilan.tombol("Cetak Nota", this::cetakNota)), BorderLayout.SOUTH);
        kartu.add(isi, BorderLayout.CENTER);
        cbStatus.saatBerubah(this::muatDaftar);

        JPanel panel = Tampilan.bening(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        panel.add(kartu, BorderLayout.CENTER);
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
            Pesan.galat(this, e);
        }
    }

    private void gantiPelanggan() {
        Pelanggan p = (Pelanggan) cbPelanggan.getSelectedItem();
        if (p != null) {
            servis.setPelanggan(p);
            String diskon = p.hitungDiskon(100) > 0 ? "diskon " + p.hitungDiskon(100) + "%" : "tanpa diskon";
            lblAturan.setText("<html>" + ("MEMBER".equals(p.getJenis()) ? "Member: " : "Reguler: ") + diskon
                    + "<br>maks. " + p.getBatasItem() + " item, garansi " + p.getLamaGaransi() + " hari</html>");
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
            Pesan.galat(this, e);
        }
    }

    private void hapusItem() {
        int baris = tabelDetail.getSelectedRow();
        if (baris < 0) {
            Pesan.galat(this, new IllegalArgumentException("Pilih dulu item pada tabel."));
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
            Pesan.info(this, "Servis tersimpan dengan nomor " + nomor + ".");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.galat(this, e);
        }
    }

    private void segarkanDetail() {
        modelDetail.setRowCount(0);
        for (DetailServis d : servis.getDaftarDetail()) {
            modelDetail.addRow(new Object[] {d.getItem().getKode(), d.getItem().getNama(),
                    d.getItem().getJenis(), d.getJumlah(), Format.rupiah(d.getHarga()),
                    Format.rupiah(d.getSubtotal())});
        }
        lblBiaya.setText(Format.rupiah(servis.getTotalBiaya()));
        lblDiskon.setText("- " + Format.rupiah(servis.getDiskon()));
        lblTotal.setText(Format.rupiah(servis.getTotalBayar()));
    }

    // ---- daftar servis ----
    private void muatDaftar() {
        try {
            String status = cbStatus.getNilai();
            daftarServis = servisService.cari(txtCari.getText().trim(), "SEMUA".equals(status) ? "" : status);
            modelDaftar.setRowCount(0);
            for (Servis s : daftarServis) {
                modelDaftar.addRow(new Object[] {s.getNoServis(), Format.tanggal(s.getTanggal()),
                        s.getPelanggan().getNama(), s.getPelanggan().getJenis(),
                        Format.rupiah(s.getTotalBiaya()), Format.rupiah(s.getDiskon()),
                        Format.rupiah(s.getTotalBayar()), s.getStatus()});
            }
        } catch (SQLException e) {
            Pesan.galat(this, e);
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
            Pesan.info(this, "Servis " + s.getNoServis() + " selesai.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.galat(this, e);
        }
    }

    private void batalkan() {
        try {
            Servis s = servisTerpilih();
            if (Pesan.konfirmasi(this, "Batalkan servis " + s.getNoServis() + "?")) {
                servisService.batalkan(s);
                mulaiBaru(); // stok pada pilihan item ikut diperbarui
                muatDaftar();
                Pesan.info(this, "Servis dibatalkan dan stok dikembalikan.");
            }
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Pesan.galat(this, e);
        }
    }

    private void cetakNota() {
        try {
            new PreviewLaporan(this, new LaporanService().buatNota(servisTerpilih().getNoServis())).setVisible(true);
        } catch (SQLException | IllegalArgumentException e) {
            Pesan.galat(this, e);
        }
    }
}
