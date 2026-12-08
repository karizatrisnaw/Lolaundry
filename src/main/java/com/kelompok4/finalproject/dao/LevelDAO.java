package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.Level;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tabel level (L000–L003): nama level, persen diskon, dan batas minimal transaksi. */
public class LevelDAO {

    static Level dariResultSet(ResultSet rs) throws SQLException {
        return new Level(
            rs.getString("Id_Level"),
            rs.getString("NamaLevel"),
            rs.getInt("Discount"),
            rs.getLong("MinTransaksi")
        );
    }

    public List<Level> getAll() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            return getAll(conn);
        }
    }

    /** Versi yang memakai koneksi yang sudah terbuka (dipakai di dalam transaksi). */
    List<Level> getAll(Connection conn) throws SQLException {
        List<Level> hasil = new ArrayList<>();
        String sql = "SELECT * FROM level ORDER BY MinTransaksi, Id_Level";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(dariResultSet(rs));
            }
        }
        return hasil;
    }

    public Level getById(String idLevel) throws SQLException {
        String sql = "SELECT * FROM level WHERE Id_Level = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idLevel);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariResultSet(rs) : null;
            }
        }
    }

    /**
     * Level tertinggi yang MinTransaksi-nya sudah tercapai oleh totalTransaksi.
     * Contoh: total 520.000 -> L002 (min 500.000).
     */
    String levelUntukTotal(Connection conn, long totalTransaksi) throws SQLException {
        String terpilih = "L000";
        for (Level l : getAll(conn)) {
            if (totalTransaksi >= l.getMinTransaksi()) {
                terpilih = l.getIdLevel();
            }
        }
        return terpilih;
    }
}
