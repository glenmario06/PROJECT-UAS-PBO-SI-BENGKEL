package id.ac.umk.sibengkel.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Dialog pesan yang seragam untuk semua form. */
public final class Pesan {
    private Pesan() {
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pertanyaan) {
        return JOptionPane.showConfirmDialog(induk, pertanyaan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Input salah ditampilkan sebagai peringatan, gangguan database sebagai kesalahan. */
    public static void galat(Component induk, Exception e) {
        if (e instanceof SQLException sql) {
            JOptionPane.showMessageDialog(induk, terjemahkan(sql), "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(induk, e.getMessage(), "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private static String terjemahkan(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (state.startsWith("08")) {
            return "MySQL tidak terhubung.\nPastikan MySQL di XAMPP sudah Start dan db.properties benar.";
        }
        return switch (e.getErrorCode()) {
            case 1045 -> "Username atau password MySQL di db.properties salah.";
            case 1049 -> "Database db_sibengkel belum ada.\nImpor dulu sql/db_sibengkel.sql.";
            case 1062 -> "Kode sudah dipakai. Gunakan kode lain.";
            case 1146 -> "Tabel di db_sibengkel tidak lengkap.\nImpor ulang sql/db_sibengkel.sql.";
            case 1451 -> "Data tidak dapat dihapus karena sudah dipakai dalam transaksi servis.";
            default -> "Terjadi kesalahan database: " + e.getMessage();
        };
    }
}
