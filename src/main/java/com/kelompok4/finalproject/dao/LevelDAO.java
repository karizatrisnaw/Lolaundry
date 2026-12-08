package com.kelompok4.finalproject.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.kelompok4.finalproject.model.Level;
import com.kelompok4.finalproject.util.Koneksi;

public class LevelDAO {

    private Level fromResultSet(ResultSet rs) throws SQLException {
        return new Level(
            rs.getString("Id_Level"),
            rs.getString("NamaLevel"),
            rs.getInt("Discount"),
            rs.getLong("MinTransaksi")
        );
    }

    public List<Level> getAll() throws SQLException {
        List<Level> hasil = new ArrayList<>();
        String sql = "SELECT * FROM level ORDER BY Id_Level";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(fromResultSet(rs));
            }
        }
        return hasil;
    }

    public Level getById(String id) throws SQLException {
        String sql = "SELECT * FROM level WHERE Id_Level = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? fromResultSet(rs) : null;
            }
        }
    }

    public void insert(Level x) throws SQLException {
        String sql = "INSERT INTO level (Id_Level, NamaLevel) VALUES (?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, x.getIdLevel());
            ps.setString(2, x.getNamaLevel());
            ps.executeUpdate();
        }
    }

    public void update(Level x) throws SQLException {
        String sql = "UPDATE level SET NamaLevel = ? WHERE Id_Level = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, x.getNamaLevel());
            ps.setString(2, x.getIdLevel());
            ps.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM level WHERE Id_Level = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
}