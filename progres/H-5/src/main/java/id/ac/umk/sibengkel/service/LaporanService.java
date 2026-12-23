package id.ac.umk.sibengkel.service;

import id.ac.umk.sibengkel.dao.LaporanDao;
import id.ac.umk.sibengkel.dao.ServisDao;
import id.ac.umk.sibengkel.model.DetailServis;
import id.ac.umk.sibengkel.model.Laporan;
import id.ac.umk.sibengkel.model.Pelanggan;
import id.ac.umk.sibengkel.model.RekapPelanggan;
import id.ac.umk.sibengkel.model.Servis;
import id.ac.umk.sibengkel.util.Format;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Menyusun isi laporan L1 (nota servis) dan L2 (rekap per periode). */
public class LaporanService {
    private final ServisDao servisDao = new ServisDao();
    private final LaporanDao laporanDao = new LaporanDao();

    /** L1: nota satu transaksi, header dan detail. */
    public Laporan buatNota(String noServis) throws SQLException {
        Servis s = servisDao.cariNomor(noServis.trim());
        if (s == null) {
            throw new IllegalArgumentException("No. servis " + noServis + " tidak ditemukan.");
        }
        Pelanggan p = s.getPelanggan();
        List<String> keterangan = List.of(
                "No. servis : " + s.getNoServis() + "   |   Tanggal : " + Format.tanggal(s.getTanggal())
                        + "   |   Status : " + s.getStatus(),
                "Pelanggan : " + p + "   |   No. polisi : " + p.getNoPolisi(),
                "Keluhan : " + s.getKeluhan(),
                "Petugas : " + s.getPetugas().getNama());
        List<String[]> baris = new ArrayList<>();
        for (DetailServis d : s.getDaftarDetail()) {
            baris.add(new String[] {d.getItem().getKode(), d.getItem().getNama(), d.getItem().getJenis(),
                    String.valueOf(d.getJumlah()), Format.rupiah(d.getHarga()), Format.rupiah(d.getSubtotal())});
        }
        List<String[]> ringkasan = List.of(
                new String[] {"Total biaya", Format.rupiah(s.getTotalBiaya())},
                new String[] {"Diskon", Format.rupiah(s.getDiskon())},
                new String[] {"Total bayar", Format.rupiah(s.getTotalBayar())});
        String garansi = "Subtotal sparepart sudah termasuk ongkos pasang. Garansi servis sampai "
                + Format.tanggal(s.getTanggal().plusDays(p.getLamaGaransi())) + ".";
        return new Laporan("NOTA SERVIS MOTOR", "Nota_" + s.getNoServis(), keterangan,
                new String[] {"Kode", "Item", "Jenis", "Jumlah", "Harga", "Subtotal"}, 3,
                baris, ringkasan, garansi);
    }

    /** L2: rekap servis selesai per pelanggan pada rentang tanggal. */
    public Laporan buatRekap(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        List<RekapPelanggan> rekap = laporanDao.rekapPelanggan(awal, akhir);
        if (rekap.isEmpty()) {
            throw new IllegalArgumentException("Tidak ada servis selesai pada periode tersebut.");
        }
        List<String[]> baris = new ArrayList<>();
        int jumlahServis = 0;
        long totalBayar = 0;
        for (RekapPelanggan r : rekap) {
            baris.add(new String[] {r.kode(), r.nama(), r.jenis(), String.valueOf(r.jumlahServis()),
                    String.valueOf(r.jumlahItem()), Format.rupiah(r.totalBiaya()),
                    Format.rupiah(r.totalDiskon()), Format.rupiah(r.totalBayar())});
            jumlahServis += r.jumlahServis();
            totalBayar += r.totalBayar();
        }
        List<String[]> ringkasan = List.of(
                new String[] {"Jumlah servis", String.valueOf(jumlahServis)},
                new String[] {"Total pendapatan", Format.rupiah(totalBayar)});
        return new Laporan("REKAP SERVIS PER PERIODE", "Rekap_" + awal + "_sd_" + akhir,
                List.of("Periode : " + Format.tanggal(awal) + " s.d. " + Format.tanggal(akhir)),
                new String[] {"Kode", "Pelanggan", "Jenis", "Servis", "Item", "Biaya", "Diskon", "Total Bayar"},
                3, baris, ringkasan, "Hanya servis berstatus SELESAI yang dihitung.");
    }
}
