package id.ac.umk.sibengkel.dao;

import id.ac.umk.sibengkel.util.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/** Angka ringkasan untuk halaman Dashboard. */
public class DashboardDao {
    /** Sparepart dengan stok di bawah angka ini dianggap menipis. */
    public static final int STOK_MINIMUM = 15;

    public record Ringkasan(int pelanggan, int member, int servisProses, long pendapatanBulanIni,
                            int servisSelesaiBulanIni, int stokMenipis) {
    }

    public Ringkasan ringkasan(LocalDate hariIni) throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM pelanggan), "
                + "(SELECT COUNT(*) FROM pelanggan WHERE jenis = 'MEMBER'), "
                + "(SELECT COUNT(*) FROM servis WHERE status = 'PROSES'), "
                + "(SELECT COALESCE(SUM(total_biaya - diskon), 0) FROM servis "
                + "   WHERE status = 'SELESAI' AND tanggal BETWEEN ? AND ?), "
                + "(SELECT COUNT(*) FROM servis WHERE status = 'SELESAI' AND tanggal BETWEEN ? AND ?), "
                + "(SELECT COUNT(*) FROM item_servis WHERE jenis = 'SPAREPART' AND stok < ?)";
        Date awal = Date.valueOf(hariIni.withDayOfMonth(1));
        Date akhir = Date.valueOf(hariIni);
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, awal);
            ps.setDate(2, akhir);
            ps.setDate(3, awal);
            ps.setDate(4, akhir);
            ps.setInt(5, STOK_MINIMUM);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Ringkasan(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getLong(4),
                        rs.getInt(5), rs.getInt(6));
            }
        }
    }
}
