package id.ac.umk.sibengkel.dao;

import id.ac.umk.sibengkel.model.DetailServis;
import id.ac.umk.sibengkel.model.ItemServis;
import id.ac.umk.sibengkel.model.ModelFactory;
import id.ac.umk.sibengkel.model.Pelanggan;
import id.ac.umk.sibengkel.model.Petugas;
import id.ac.umk.sibengkel.model.Servis;
import id.ac.umk.sibengkel.util.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel servis dan detail_servis. Penyimpanan memakai satu transaksi JDBC. */
public class ServisDao {
    private static final String SQL_HEADER =
            "SELECT s.*, p.kode, p.nama, p.no_hp, p.no_polisi, p.jenis, p.info_khusus, "
            + "t.username, t.nama AS nama_petugas "
            + "FROM servis s JOIN pelanggan p ON p.id = s.pelanggan_id "
            + "JOIN petugas t ON t.id = s.petugas_id ";

    /** Header, semua detail, dan stok berhasil bersama atau dibatalkan bersama. */
    public void simpan(Servis servis) throws SQLException {
        try (Connection con = Koneksi.getKoneksi()) {
            con.setAutoCommit(false);
            try {
                servis.setNoServis(buatNomor(con, servis.getTanggal()));
                servis.setId(simpanHeader(con, servis));
                for (DetailServis d : servis.getDaftarDetail()) {
                    simpanDetail(con, servis.getId(), d);
                    int pakai = d.getItem().getPemakaianStok(d.getJumlah());
                    String sql = "UPDATE item_servis SET stok = stok - ? WHERE id = ? AND stok >= ?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, pakai);
                        ps.setInt(2, d.getItem().getId());
                        ps.setInt(3, pakai);
                        if (ps.executeUpdate() == 0) {
                            throw new IllegalStateException(
                                    "Stok " + d.getItem().getNama() + " tidak cukup.");
                        }
                    }
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Membatalkan servis PROSES dan mengembalikan stok dalam satu transaksi. */
    public void batalkan(Servis servis) throws SQLException {
        try (Connection con = Koneksi.getKoneksi()) {
            con.setAutoCommit(false);
            try {
                ubahStatus(con, servis.getId(), Servis.BATAL);
                for (DetailServis d : servis.getDaftarDetail()) {
                    int pakai = d.getItem().getPemakaianStok(d.getJumlah());
                    String sql = "UPDATE item_servis SET stok = stok + ? WHERE id = ?";
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, pakai);
                        ps.setInt(2, d.getItem().getId());
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void selesaikan(int id) throws SQLException {
        try (Connection con = Koneksi.getKoneksi()) {
            ubahStatus(con, id, Servis.SELESAI);
        }
    }

    /** Daftar header servis; status kosong berarti semua status. */
    public List<Servis> cariHeader(String kataKunci, String status) throws SQLException {
        String sql = SQL_HEADER + "WHERE (s.no_servis LIKE ? OR p.nama LIKE ?) "
                + "AND (? = '' OR s.status = ?) ORDER BY s.no_servis DESC";
        List<Servis> hasil = new ArrayList<>();
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kataKunci + "%");
            ps.setString(2, "%" + kataKunci + "%");
            ps.setString(3, status);
            ps.setString(4, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Servis servis = petakanHeader(rs);
                    muatDetail(con, servis);
                    hasil.add(servis);
                }
            }
        }
        return hasil;
    }

    /** Satu servis lengkap dengan detailnya, atau null bila nomor tidak ada. */
    public Servis cariNomor(String noServis) throws SQLException {
        try (Connection con = Koneksi.getKoneksi();
             PreparedStatement ps = con.prepareStatement(SQL_HEADER + "WHERE s.no_servis = ?")) {
            ps.setString(1, noServis);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Servis servis = petakanHeader(rs);
                muatDetail(con, servis);
                return servis;
            }
        }
    }

    // ---- method bantu, memakai koneksi dari pemanggil ----

    /** Nomor berurut per tanggal, contoh SRV-20261223-001. */
    private String buatNomor(Connection con, LocalDate tanggal) throws SQLException {
        String awalan = "SRV-" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String sql = "SELECT MAX(no_servis) FROM servis WHERE no_servis LIKE ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                String terakhir = rs.getString(1);
                int urut = terakhir == null ? 1 : Integer.parseInt(terakhir.substring(awalan.length())) + 1;
                return awalan + String.format("%03d", urut);
            }
        }
    }

    private int simpanHeader(Connection con, Servis s) throws SQLException {
        String sql = "INSERT INTO servis (no_servis, tanggal, pelanggan_id, petugas_id, keluhan, status, "
                + "total_biaya, diskon) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getNoServis());
            ps.setDate(2, Date.valueOf(s.getTanggal()));
            ps.setInt(3, s.getPelanggan().getId());
            ps.setInt(4, s.getPetugas().getId());
            ps.setString(5, s.getKeluhan());
            ps.setString(6, s.getStatus());
            ps.setLong(7, s.getTotalBiaya());
            ps.setLong(8, s.getDiskon());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return kunci.getInt(1);
            }
        }
    }

    private void simpanDetail(Connection con, int servisId, DetailServis d) throws SQLException {
        String sql = "INSERT INTO detail_servis (servis_id, item_id, jumlah, harga, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, servisId);
            ps.setInt(2, d.getItem().getId());
            ps.setInt(3, d.getJumlah());
            ps.setLong(4, d.getHarga());
            ps.setLong(5, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    /** Hanya servis berstatus PROSES yang boleh berubah status. */
    private void ubahStatus(Connection con, int id, String statusBaru) throws SQLException {
        String sql = "UPDATE servis SET status = ? WHERE id = ? AND status = 'PROSES'";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, id);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Servis ini sudah selesai atau sudah dibatalkan.");
            }
        }
    }

    private void muatDetail(Connection con, Servis servis) throws SQLException {
        String sql = "SELECT d.jumlah, d.harga AS harga_transaksi, d.subtotal, i.* "
                + "FROM detail_servis d JOIN item_servis i ON i.id = d.item_id "
                + "WHERE d.servis_id = ? ORDER BY d.id";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, servis.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemServis item = ModelFactory.buatItem(rs.getString("jenis"));
                    item.setId(rs.getInt("id"));
                    item.setKode(rs.getString("kode"));
                    item.setNama(rs.getString("nama"));
                    item.setHarga(rs.getLong("harga"));
                    item.setStok(rs.getInt("stok"));
                    item.setInfoKhusus(rs.getString("info_khusus"));
                    servis.muatDetail(item, rs.getInt("jumlah"),
                            rs.getLong("harga_transaksi"), rs.getLong("subtotal"));
                }
            }
        }
    }

    private Servis petakanHeader(ResultSet rs) throws SQLException {
        Pelanggan p = ModelFactory.buatPelanggan(rs.getString("jenis"));
        p.setId(rs.getInt("pelanggan_id"));
        p.setKode(rs.getString("kode"));
        p.setNama(rs.getString("nama"));
        p.setNoHp(rs.getString("no_hp"));
        p.setNoPolisi(rs.getString("no_polisi"));
        p.setInfoKhusus(rs.getString("info_khusus"));
        Petugas petugas = new Petugas(rs.getInt("petugas_id"), rs.getString("username"), null,
                rs.getString("nama_petugas"));
        Servis servis = new Servis(p, petugas, rs.getString("keluhan"));
        servis.setId(rs.getInt("id"));
        servis.setNoServis(rs.getString("no_servis"));
        servis.setTanggal(rs.getDate("tanggal").toLocalDate());
        servis.setStatus(rs.getString("status"));
        return servis;
    }
}
