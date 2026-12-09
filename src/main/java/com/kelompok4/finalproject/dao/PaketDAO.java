package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaketDAO {

    private Paket dariResultSet(ResultSet rs) throws SQLException {
        return new Paket(
            rs.getString("Id_Paket"),
            rs.getString("Nama_Paket"),
            rs.getLong("Harga_Paket"),
            rs.getInt("Estimasi_Pengerjaan")
        );
    }

    public List<Paket> getAll() throws SQLException {
        List<Paket> hasil = new ArrayList<>();

        String sql = "SELECT Id_Paket, Nama_Paket, Harga_Paket, Estimasi_Pengerjaan "
                   + "FROM paket ORDER BY Id_Paket";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(dariResultSet(rs));
            }
        }
        return hasil;
    }

    public Paket getById(String id) throws SQLException {
        String sql = "SELECT Id_Paket, Nama_Paket, Harga_Paket, Estimasi_Pengerjaan "
                   + "FROM paket WHERE Id_Paket = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return dariResultSet(rs);
                }
                return null;
            }
        }
    }

    public void insert(Paket paket) throws SQLException {
        String sql = "INSERT INTO paket (Id_Paket, Nama_Paket, Harga_Paket, Estimasi_Pengerjaan) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, paket.getIdPaket());
            ps.setString(2, paket.getNamaPaket());
            ps.setLong(3, paket.getHargaPaket());
            ps.setInt(4, paket.getEstimasiPengerjaan());

            ps.executeUpdate();
        }
    }

    public void update(Paket paket) throws SQLException {
        String sql = "UPDATE paket SET Nama_Paket = ?, Harga_Paket = ?, Estimasi_Pengerjaan = ? "
                   + "WHERE Id_Paket = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, paket.getNamaPaket());
            ps.setLong(2, paket.getHargaPaket());
            ps.setInt(3, paket.getEstimasiPengerjaan());
            ps.setString(4, paket.getIdPaket());

            ps.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM paket WHERE Id_Paket = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    public String generateNextId() throws SQLException {
        String sql = "SELECT Id_Paket FROM paket";
        int terbesar = 0;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String id = rs.getString("Id_Paket");
                if (id == null) {
                    continue;
                }
                String angka = id.trim().replaceAll("[^0-9]", "");
                if (!angka.isEmpty()) {
                    int n = Integer.parseInt(angka);
                    if (n > terbesar) {
                        terbesar = n;
                    }
                }
            }
        }

        return String.format("PA%03d", terbesar + 1);
    }
}
