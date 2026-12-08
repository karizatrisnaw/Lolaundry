package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.exception.DataAccessException;
import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Akses tabel detail_pesanan. */
public class DetailPesananDAO {

    // 1. Mengubah satu baris hasil JOIN (detail_pesanan + paket) menjadi objek DetailPesanan
    private DetailPesanan fromResultSet(ResultSet rs) throws SQLException {
        Paket paket = null;
        String idPaket = rs.getString("Id_Paket");
        if (idPaket != null) {
            paket = new Paket(
                idPaket,
                rs.getString("Nama_Paket"),
                rs.getLong("Harga_Paket"),
                rs.getInt("Estimasi_Pengerjaan")
            );
        }

        return new DetailPesanan(
            rs.getString("Id_Detail"),
            rs.getString("Id_Pesanan"),
            paket,
            rs.getLong("Harga_Detail"),
            rs.getLong("Total_Biaya"),
            rs.getInt("Berat_Pesanan")
        );
    }

    // 2. Mengambil semua item detail milik satu pesanan tertentu
    public List<DetailPesanan> getByIdPesanan(String idPesanan) {
        List<DetailPesanan> hasil = new ArrayList<>();
        String sql = "SELECT d.*, p.Nama_Paket, p.Harga_Paket, p.Estimasi_Pengerjaan "
                   + "FROM detail_pesanan d "
                   + "LEFT JOIN paket p ON d.Id_Paket = p.Id_Paket "
                   + "WHERE d.Id_Pesanan = ? "
                   + "ORDER BY d.Id_Detail";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(fromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil detail pesanan untuk ID: " + idPesanan, e);
        }

        return hasil;
    }

    // 3. Menyimpan satu item detail pesanan baru
    public void insert(DetailPesanan detail) {
        String sql = "INSERT INTO detail_pesanan (Id_Detail, Id_Pesanan, Id_Paket, Harga_Detail, Total_Biaya, Berat_Pesanan) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, detail.getIdDetail());
            ps.setString(2, detail.getIdPesanan());
            ps.setString(3, detail.getIdPaket());
            ps.setLong(4, detail.getHargaDetail());
            ps.setLong(5, detail.getTotalBiaya());
            ps.setInt(6, detail.getBeratPesanan());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menyimpan detail pesanan", e);
        }
    }

    // 4. Menghapus seluruh item detail milik satu pesanan tertentu
    public void deleteByIdPesanan(String idPesanan) {
        String sql = "DELETE FROM detail_pesanan WHERE Id_Pesanan = ?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, idPesanan);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghapus detail pesanan untuk ID: " + idPesanan, e);
        }
    }
}