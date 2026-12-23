package id.ac.umk.sibengkel.service;

import id.ac.umk.sibengkel.dao.ItemServisDao;
import id.ac.umk.sibengkel.dao.ServisDao;
import id.ac.umk.sibengkel.model.DetailServis;
import id.ac.umk.sibengkel.model.ItemServis;
import id.ac.umk.sibengkel.model.Servis;
import java.sql.SQLException;
import java.util.List;

/** Aturan bisnis transaksi servis. Form memanggil class ini, bukan ServisDao. */
public class ServisService {
    private final ServisDao servisDao = new ServisDao();
    private final ItemServisDao itemDao = new ItemServisDao();

    public void simpan(Servis servis) throws SQLException {
        if (servis.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu item servis.");
        }
        periksaBatasItem(servis);
        periksaStok(servis);
        servisDao.simpan(servis);
    }

    public void selesaikan(Servis servis) throws SQLException {
        servisDao.selesaikan(servis.getId());
    }

    public void batalkan(Servis servis) throws SQLException {
        servisDao.batalkan(servis);
    }

    public List<Servis> cari(String kataKunci, String status) throws SQLException {
        return servisDao.cariHeader(kataKunci, status);
    }

    private void periksaBatasItem(Servis servis) {
        int batas = servis.getPelanggan().getBatasItem(); // dynamic binding
        if (servis.getDaftarDetail().size() > batas) {
            throw new IllegalArgumentException("Pelanggan " + servis.getPelanggan().getJenis()
                    + " maksimal " + batas + " macam item per servis.");
        }
    }

    private void periksaStok(Servis servis) throws SQLException {
        for (DetailServis d : servis.getDaftarDetail()) {
            ItemServis terbaru = itemDao.cariId(d.getItem().getId());
            if (terbaru == null) {
                throw new IllegalArgumentException("Item " + d.getItem().getNama() + " sudah dihapus.");
            }
            if (!terbaru.isStokCukup(d.getJumlah())) {
                throw new IllegalArgumentException("Stok " + terbaru.getNama() + " tidak cukup. Sisa stok: "
                        + terbaru.getStok() + ".");
            }
        }
    }
}
