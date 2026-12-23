package id.ac.umk.sibengkel.dao;

import id.ac.umk.sibengkel.model.ItemServis;
import id.ac.umk.sibengkel.model.ModelFactory;
import id.ac.umk.sibengkel.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemServisDao implements Dao<ItemServis> {

    @Override
    public void simpan(ItemServis item) throws SQLException {
        String sql = "INSERT INTO item_servis (kode, nama, harga, stok, jenis, info_khusus) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, item);
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(ItemServis item) throws SQLException {
        String sql = "UPDATE item_servis SET kode = ?, nama = ?, harga = ?, "
                + "stok = ?, jenis = ?, info_khusus = ? WHERE id = ?";
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, item);
            ps.setInt(7, item.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement("DELETE FROM item_servis WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<ItemServis> cariSemua() throws SQLException {
        return cari("");
    }

    /** Mencari berdasarkan sebagian kode atau nama, semua jenis. */
    public List<ItemServis> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, "");
    }

    /** Overloading: pencarian yang juga disaring menurut jenis (kosong = semua jenis). */
    public List<ItemServis> cari(String kataKunci, String jenis) throws SQLException {
        String sql = "SELECT * FROM item_servis WHERE (kode LIKE ? OR nama LIKE ?) "
                + "AND (? = '' OR jenis = ?) ORDER BY kode";
        List<ItemServis> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kataKunci + "%");
            ps.setString(2, "%" + kataKunci + "%");
            ps.setString(3, jenis);
            ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    /** Benar bila kode sudah dipakai data lain (selain idKecuali). */
    public boolean kodeSudahAda(String kode, int idKecuali) throws SQLException {
        String sql = "SELECT 1 FROM item_servis WHERE kode = ? AND id <> ?";
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setInt(2, idKecuali);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Mengambil data terbaru satu item, misalnya untuk memeriksa stok. */
    public ItemServis cariId(int id) throws SQLException {
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM item_servis WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    private void isiParameter(PreparedStatement ps, ItemServis item) throws SQLException {
        ps.setString(1, item.getKode());
        ps.setString(2, item.getNama());
        ps.setLong(3, item.getHarga());
        ps.setInt(4, item.getStok());
        ps.setString(5, item.getJenis());
        ps.setString(6, item.getInfoKhusus());
    }

    /** Pemetaan satu baris tabel menjadi object subclass yang sesuai. */
    private ItemServis petakan(ResultSet rs) throws SQLException {
        ItemServis item = ModelFactory.buatItem(rs.getString("jenis"));
        item.setId(rs.getInt("id"));
        item.setKode(rs.getString("kode"));
        item.setNama(rs.getString("nama"));
        item.setHarga(rs.getLong("harga"));
        item.setStok(rs.getInt("stok"));
        item.setInfoKhusus(rs.getString("info_khusus"));
        return item;
    }
}
