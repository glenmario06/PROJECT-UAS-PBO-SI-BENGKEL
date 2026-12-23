package id.ac.umk.sibengkel.dao;

import id.ac.umk.sibengkel.model.Petugas;
import id.ac.umk.sibengkel.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDao {

    /** Mengembalikan petugas bila cocok, atau null. Password disimpan sebagai hash SHA-256. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nama FROM petugas WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Petugas(rs.getInt("id"), rs.getString("username"), null, rs.getString("nama"));
            }
        }
    }
}
