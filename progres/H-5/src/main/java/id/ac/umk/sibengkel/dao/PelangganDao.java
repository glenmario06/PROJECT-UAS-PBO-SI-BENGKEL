package id.ac.umk.sibengkel.dao;

import id.ac.umk.sibengkel.model.Pelanggan;
import id.ac.umk.sibengkel.model.ModelFactory;
import id.ac.umk.sibengkel.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganDao implements Dao<Pelanggan> {

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (kode, nama, no_hp, no_polisi, jenis, info_khusus) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET kode = ?, nama = ?, no_hp = ?, "
                + "no_polisi = ?, jenis = ?, info_khusus = ? WHERE id = ?";
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pelanggan WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("");
    }

    /** Mencari berdasarkan sebagian kode atau nama, semua jenis. */
    public List<Pelanggan> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, "");
    }

    /** Overloading: pencarian yang juga disaring menurut jenis (kosong = semua jenis). */
    public List<Pelanggan> cari(String kataKunci, String jenis) throws SQLException {
        String sql = "SELECT * FROM pelanggan WHERE (kode LIKE ? OR nama LIKE ?) "
                + "AND (? = '' OR jenis = ?) ORDER BY kode";
        List<Pelanggan> hasil = new ArrayList<>();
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
        String sql = "SELECT 1 FROM pelanggan WHERE kode = ? AND id <> ?";
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setInt(2, idKecuali);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void isiParameter(PreparedStatement ps, Pelanggan p) throws SQLException {
        ps.setString(1, p.getKode());
        ps.setString(2, p.getNama());
        ps.setString(3, p.getNoHp());
        ps.setString(4, p.getNoPolisi());
        ps.setString(5, p.getJenis());
        ps.setString(6, p.getInfoKhusus());
    }

    /** Pemetaan satu baris tabel menjadi object subclass yang sesuai. */
    private Pelanggan petakan(ResultSet rs) throws SQLException {
        Pelanggan p = ModelFactory.buatPelanggan(rs.getString("jenis"));
        p.setId(rs.getInt("id"));
        p.setKode(rs.getString("kode"));
        p.setNama(rs.getString("nama"));
        p.setNoHp(rs.getString("no_hp"));
        p.setNoPolisi(rs.getString("no_polisi"));
        p.setInfoKhusus(rs.getString("info_khusus"));
        return p;
    }
}
