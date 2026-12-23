package id.ac.umk.sibengkel.view;

import id.ac.umk.sibengkel.dao.DashboardDao;
import id.ac.umk.sibengkel.dao.ItemServisDao;
import id.ac.umk.sibengkel.model.ItemServis;
import id.ac.umk.sibengkel.model.Servis;
import id.ac.umk.sibengkel.service.ServisService;
import id.ac.umk.sibengkel.util.Format;
import id.ac.umk.sibengkel.util.Pesan;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Halaman Dashboard: empat angka ringkasan, servis terbaru, dan sparepart yang stoknya menipis. */
class PanelDashboard extends JPanel {
    private static final int JUMLAH_SERVIS_TERBARU = 6;

    PanelDashboard(Runnable bukaItemServis) {
        super(new BorderLayout(0, 20));
        setOpaque(false);
        try {
            DashboardDao.Ringkasan r = new DashboardDao().ringkasan(LocalDate.now());
            JPanel statistik = Tampilan.bening(new GridLayout(1, 4, 20, 0));
            statistik.add(kartuAngka("users", Tema.BIRU, Tema.BIRU_MUDA, "Pelanggan",
                    String.valueOf(r.pelanggan()), r.member() + " member"));
            statistik.add(kartuAngka("clipboard", Tema.KUNING, Tema.KUNING_MUDA, "Servis Diproses",
                    String.valueOf(r.servisProses()), "masih dikerjakan"));
            statistik.add(kartuAngka("banknote", Tema.HIJAU, Tema.HIJAU_MUDA, "Pendapatan Bulan Ini",
                    Format.rupiahRingkas(r.pendapatanBulanIni()), r.servisSelesaiBulanIni() + " servis selesai",
                    Format.rupiah(r.pendapatanBulanIni())));
            statistik.add(kartuAngka("alert", Tema.MERAH, Tema.MERAH_MUDA, "Stok Menipis",
                    r.stokMenipis() + " item", "stok di bawah " + DashboardDao.STOK_MINIMUM));
            add(statistik, BorderLayout.NORTH);

            add(kartuServisTerbaru(), BorderLayout.CENTER);
            add(kartuStokMenipis(bukaItemServis), BorderLayout.EAST);
        } catch (SQLException e) {
            Pesan.galat(this, e);
        }
    }

    private static JComponent kartuAngka(String ikon, Color warna, Color latar, String judul, String angka, String sub) {
        return kartuAngka(ikon, warna, latar, judul, angka, sub, null);
    }

    /** tooltip berisi nilai lengkap bila angka di kartu diringkas. */
    private static JComponent kartuAngka(String ikon, Color warna, Color latar, String judul, String angka, String sub,
            String tooltip) {
        Kartu kartu = new Kartu();
        kartu.setToolTipText(tooltip);
        JPanel teks = Tampilan.bening(new BorderLayout(0, 4));
        teks.add(Tampilan.teks(judul, 12f, Font.BOLD, Tema.REDUP), BorderLayout.NORTH);
        teks.add(Tampilan.teks(angka, 24f, Font.BOLD, Tema.TEKS), BorderLayout.CENTER);
        teks.add(Tampilan.teks(sub, 11f, Font.PLAIN, Tema.SAMAR), BorderLayout.SOUTH);
        JPanel isi = Tampilan.bening(new BorderLayout(14, 0));
        isi.add(teks, BorderLayout.CENTER);
        JPanel atas = Tampilan.bening(new BorderLayout());
        atas.add(Tampilan.gelembungIkon(ikon, warna, latar, 44), BorderLayout.NORTH);
        isi.add(atas, BorderLayout.EAST);
        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    private static JComponent kartuServisTerbaru() throws SQLException {
        Kartu kartu = new Kartu("Servis Terbaru", "Transaksi paling akhir dari semua status");
        DefaultTableModel model = Tampilan.modelTabel("No. Servis", "Tanggal", "Pelanggan", "Total Bayar", "Status");
        List<Servis> semua = new ServisService().cari("", "");
        for (Servis s : semua.subList(0, Math.min(JUMLAH_SERVIS_TERBARU, semua.size()))) {
            model.addRow(new Object[] {s.getNoServis(), Format.tanggal(s.getTanggal()), s.getPelanggan().getNama(),
                    Format.rupiah(s.getTotalBayar()), s.getStatus()});
        }
        JTable tabel = Tampilan.tabel(model, 3);
        tabel.setRowSelectionAllowed(false);
        Tampilan.lebarKolom(tabel, 150, 90, 140, 100, 90);
        Tampilan.labelWarna(tabel, 4);
        kartu.add(Tampilan.gulir(tabel), BorderLayout.CENTER);
        return kartu;
    }

    private static JComponent kartuStokMenipis(Runnable bukaItemServis) throws SQLException {
        Kartu kartu = new Kartu("Stok Menipis", "Sparepart perlu dipesan ulang");
        List<JComponent> baris = new ArrayList<>();
        for (ItemServis item : new ItemServisDao().cari("", "SPAREPART")) {
            if (item.getStok() < DashboardDao.STOK_MINIMUM) {
                JPanel b = Tampilan.bening(new BorderLayout(8, 0));
                JPanel teks = Tampilan.bening(new BorderLayout(0, 1));
                teks.add(Tampilan.teks(item.getNama(), 13f, Font.BOLD, Tema.TEKS), BorderLayout.NORTH);
                teks.add(Tampilan.keterangan(item.getKode() + "  -  " + item.getInfoKhusus()), BorderLayout.CENTER);
                b.add(teks, BorderLayout.CENTER);
                JPanel pil = Tampilan.bening(new java.awt.GridBagLayout());
                pil.add(Tampilan.lencana(item.getStok() + " pcs", Tema.MERAH, Tema.MERAH_MUDA));
                b.add(pil, BorderLayout.EAST);
                b.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
                baris.add(b);
            }
        }
        if (baris.isEmpty()) {
            baris.add(Tampilan.keterangan("Semua stok aman."));
        }
        // daftar bisa di-scroll bila sparepart yang menipis banyak
        JScrollPane gulir = new JScrollPane(Tampilan.tumpuk(10, baris.toArray(JComponent[]::new)));
        gulir.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        kartu.add(gulir, BorderLayout.CENTER);
        kartu.add(Tampilan.tombol("Buka Item Servis", bukaItemServis), BorderLayout.SOUTH);
        kartu.setPreferredSize(new Dimension(300, 0));
        return kartu;
    }
}
