package id.ac.umk.sibengkel.dao;

import id.ac.umk.sibengkel.util.Koneksi;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Membuat database, 5 tabel, dan data contoh bila belum ada di MySQL. */
public class PersiapanDatabase {
    private static final String NAMA_DATABASE = "db_sibengkel";
    private static final String FILE_SCRIPT = "sql/db_sibengkel.sql";

    /** Script hanya dijalankan bila database belum memiliki tabel, jadi data lama tidak hilang. */
    public void pastikanAda() throws SQLException {
        try (Connection con = Koneksi.getKoneksiServer()) {
            if (!sudahAdaTabel(con)) {
                jalankanScript(con);
            }
        }
    }

    private boolean sudahAdaTabel(Connection con) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, NAMA_DATABASE);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private void jalankanScript(Connection con) throws SQLException {
        String script = bacaScript().replaceAll("(?m)^--.*$", ""); // buang baris komentar
        try (Statement st = con.createStatement()) {
            for (String perintah : script.split(";\\s*(\\r?\\n|$)")) {
                if (!perintah.isBlank()) {
                    st.execute(perintah);
                }
            }
        }
    }

    private String bacaScript() throws SQLException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(FILE_SCRIPT)) {
            if (in == null) {
                throw new SQLException("File " + FILE_SCRIPT + " tidak ditemukan.");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SQLException("File " + FILE_SCRIPT + " tidak dapat dibaca.", e);
        }
    }
}
