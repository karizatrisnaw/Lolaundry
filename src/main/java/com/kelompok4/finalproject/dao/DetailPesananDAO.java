package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.exception.BeratTidakValidException;
import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tabel detail_pesanan JOIN paket (supaya nama paket & estimasi ikut terbaca).
 * Id detail: DT001, DT002, ...
 * Harga_Detail = harga per kg saat pesanan dibuat, jadi struk lama tidak berubah walau harga paket naik.
 */
public class DetailPesananDAO {

    private static final String SELECT =
        "SELECT d.Id_Detail, d.Id_Pesanan, d.Id_Paket, d.Harga_Detail, d.Total_Biaya, d.Berat_Pesanan,"
        + " pk.Nama_Paket, pk.Harga_Paket, pk.Estimasi_Pengerjaan"
        + " FROM detail_pesanan d LEFT JOIN paket pk ON pk.Id_Paket = d.Id_Paket";

    private DetailPesanan dariResultSet(ResultSet rs) throws SQLException {
        Paket paket = new Paket(
            rs.getString("Id_Paket"),
            rs.getString("Nama_Paket") == null ? "(paket terhapus)" : rs.getString("Nama_Paket"),
            rs.getLong("Harga_Paket"),
            rs.getInt("Estimasi_Pengerjaan"));
        try {
            return new DetailPesanan(
                rs.getString("Id_Detail"),
                rs.getString("Id_Pesanan"),
                paket,
                rs.getLong("Harga_Detail"),
                rs.getLong("Total_Biaya"),
                rs.getInt("Berat_Pesanan"));
        } catch (BeratTidakValidException e) {
            // data di database rusak (berat 0 / minus); laporkan sebagai error database
            throw new SQLException("Berat tidak valid di detail " + rs.getString("Id_Detail") + ": " + e.getMessage(), e);
        }
    }

    public List<DetailPesanan> getByPesanan(String idPesanan) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            return getByPesanan(conn, idPesanan);
        }
    }

    List<DetailPesanan> getByPesanan(Connection conn, String idPesanan) throws SQLException {
        List<DetailPesanan> hasil = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SELECT + " WHERE d.Id_Pesanan = ? ORDER BY d.Id_Detail")) {
            ps.setString(1, idPesanan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariResultSet(rs));
                }
            }
        }
        return hasil;
    }

    /** Semua detail dikelompokkan per Id_Pesanan (satu query, dipakai saat memuat banyak pesanan). */
    Map<String, List<DetailPesanan>> getSemuaPerPesanan(Connection conn) throws SQLException {
        Map<String, List<DetailPesanan>> hasil = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(SELECT + " ORDER BY d.Id_Detail");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DetailPesanan d = dariResultSet(rs);
                hasil.computeIfAbsent(d.getIdPesanan(), k -> new ArrayList<>()).add(d);
            }
        }
        return hasil;
    }

    public String generateNextId() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            return KodeId.berikutnya(conn, "detail_pesanan", "Id_Detail", "DT");
        }
    }

    /**
     * Simpan satu detail memakai koneksi transaksi milik PesananDAO.
     * Id detail dibuat di sini juga (di dalam transaksi yang sama).
     */
    void insert(Connection conn, DetailPesanan d) throws SQLException {
        d.setIdDetail(KodeId.berikutnya(conn, "detail_pesanan", "Id_Detail", "DT"));
        String sql = "INSERT INTO detail_pesanan (Id_Detail, Id_Pesanan, Id_Paket, Harga_Detail, Total_Biaya, Berat_Pesanan)"
            + " VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getIdDetail());
            ps.setString(2, d.getIdPesanan());
            ps.setString(3, d.getIdPaket());
            ps.setLong(4, d.getHargaDetail());
            ps.setLong(5, d.getTotalBiaya());
            ps.setInt(6, d.getBeratPesanan());
            ps.executeUpdate();
        }
    }
}
