package id.ac.umk.sibengkel.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak CRUD yang dipakai ulang oleh DAO master. */
public interface Dao<T> {
    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(int id) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
