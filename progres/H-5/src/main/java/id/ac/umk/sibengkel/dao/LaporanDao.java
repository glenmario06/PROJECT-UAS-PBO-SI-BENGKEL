package id.ac.umk.sibengkel.dao;

import id.ac.umk.sibengkel.model.RekapPelanggan;
import id.ac.umk.sibengkel.util.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanDao {

    /**
     * Rekap servis SELESAI per pelanggan. Detail dijumlahkan dulu per servis (subquery)
     * supaya diskon di header tidak terhitung ganda akibat JOIN.
     */
    public List<RekapPelanggan> rekapPelanggan(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT p.kode, p.nama, p.jenis, COUNT(s.id) AS jumlah_servis, "
                + "SUM(d.jumlah_item) AS jumlah_item, SUM(d.biaya) AS total_biaya, "
                + "SUM(s.diskon) AS total_diskon "
                + "FROM pelanggan p "
                + "JOIN servis s ON s.pelanggan_id = p.id "
                + "JOIN (SELECT servis_id, SUM(jumlah) AS jumlah_item, SUM(subtotal) AS biaya "
                + "      FROM detail_servis GROUP BY servis_id) d ON d.servis_id = s.id "
                + "WHERE s.status = 'SELESAI' AND s.tanggal BETWEEN ? AND ? "
                + "GROUP BY p.id, p.kode, p.nama, p.jenis ORDER BY total_biaya DESC, p.kode";
        List<RekapPelanggan> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapPelanggan(rs.getString("kode"), rs.getString("nama"),
                            rs.getString("jenis"), rs.getInt("jumlah_servis"), rs.getInt("jumlah_item"),
                            rs.getLong("total_biaya"), rs.getLong("total_diskon")));
                }
            }
        }
        return hasil;
    }
}
