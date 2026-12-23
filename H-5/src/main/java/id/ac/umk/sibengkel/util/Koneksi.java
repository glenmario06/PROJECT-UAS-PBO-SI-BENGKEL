package id.ac.umk.sibengkel.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class yang membuka koneksi MySQL. Pengaturannya dibaca dari db.properties. */
public final class Koneksi {
    private static final String NAMA_FILE = "db.properties";

    private Koneksi() {
    }

    /** Pemanggil wajib menutup koneksi (pakai try-with-resources). */
    public static Connection getKoneksi() throws SQLException {
        Properties p = bacaPengaturan();
        return DriverManager.getConnection(
                p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password", ""));
    }

    /** Koneksi ke server MySQL tanpa memilih database, dipakai saat database belum dibuat. */
    public static Connection getKoneksiServer() throws SQLException {
        Properties p = bacaPengaturan();
        String url = p.getProperty("db.url").replaceFirst("^(jdbc:mysql://[^/]+/)[^?]*", "$1");
        return DriverManager.getConnection(url, p.getProperty("db.user"), p.getProperty("db.password", ""));
    }

    /** db.properties di folder kerja didahulukan; bila tidak ada, dipakai yang di dalam aplikasi. */
    private static Properties bacaPengaturan() throws SQLException {
        Path luar = Path.of(NAMA_FILE);
        try (InputStream in = Files.exists(luar)
                ? Files.newInputStream(luar)
                : Koneksi.class.getClassLoader().getResourceAsStream(NAMA_FILE)) {
            if (in == null) {
                throw new SQLException("File " + NAMA_FILE + " tidak ditemukan.");
            }
            Properties p = new Properties();
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new SQLException("File " + NAMA_FILE + " tidak dapat dibaca.", e);
        }
    }
}
