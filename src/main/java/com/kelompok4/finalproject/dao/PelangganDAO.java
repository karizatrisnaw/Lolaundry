package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.Level;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabel pelanggan JOIN level.
 * Objek dibuat lewat factory Pelanggan.buat(Id_Level, ...), jadi hasilnya otomatis
 * PelangganLv0 / Lv1 / Lv2 / Lv3 sesuai levelnya (inilah polimorfisme dari database).
 * Id pelanggan: LA001, LA002, ...
 */
public class PelangganDAO {

    /** Kolom yang dipilih di semua query pelanggan (dipakai juga oleh PesananDAO). */
    static final String KOLOM =
        "pl.Id_Pelanggan, pl.Nama_Pelanggan, pl.NoHP_Pelanggan, pl.Id_Level, pl.Total_Transaksi,"
        + " lv.NamaLevel, lv.Discount, lv.MinTransaksi";

    private static final String SELECT =
        "SELECT " + KOLOM + " FROM pelanggan pl LEFT JOIN level lv ON lv.Id_Level = pl.Id_Level";

    /** Satu baris hasil JOIN -> objek turunan Pelanggan yang tepat. */
    static Pelanggan dariResultSet(ResultSet rs) throws SQLException {
        String idLevel = Pelanggan.normalisasiIdLevel(rs.getString("Id_Level"));
        Level level = rs.getString("NamaLevel") == null ? null
            : new Level(idLevel, rs.getString("NamaLevel"), rs.getInt("Discount"), rs.getLong("MinTransaksi"));
        return Pelanggan.buat(
            idLevel,
            rs.getString("Id_Pelanggan"),
            rs.getString("Nama_Pelanggan"),
            rs.getString("NoHP_Pelanggan"),
            rs.getLong("Total_Transaksi"),
            level
        );
    }

    public List<Pelanggan> getAll() throws SQLException {
        return query(SELECT + " ORDER BY pl.Id_Pelanggan", null);
    }

    /** Cari berdasarkan id, nama, atau no HP (sebagian kata juga boleh). */
    public List<Pelanggan> cari(String kunci) throws SQLException {
        if (kunci == null || kunci.isBlank()) {
            return getAll();
        }
        return query(SELECT + " WHERE pl.Id_Pelanggan LIKE ? OR pl.Nama_Pelanggan LIKE ? OR pl.NoHP_Pelanggan LIKE ?"
            + " ORDER BY pl.Id_Pelanggan", "%" + kunci.trim() + "%");
    }

    private List<Pelanggan> query(String sql, String pola) throws SQLException {
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pola != null) {
                ps.setString(1, pola);
                ps.setString(2, pola);
                ps.setString(3, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariResultSet(rs));
                }
            }
        }
        return hasil;
    }

    public Pelanggan getById(String idPelanggan) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " WHERE pl.Id_Pelanggan = ?")) {
            ps.setString(1, idPelanggan == null ? "" : idPelanggan.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariResultSet(rs) : null;
            }
        }
    }

    /**
     * Dipakai layar Pesanan Baru: isian bisa id (LA001) atau no HP persis.
     * Kalau tidak ketemu, coba nama yang mengandung kata kunci (ambil yang pertama).
     */
    public Pelanggan cariSatu(String kunci) throws SQLException {
        if (kunci == null || kunci.isBlank()) {
            return null;
        }
        String k = kunci.trim();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 SELECT + " WHERE pl.Id_Pelanggan = ? OR pl.NoHP_Pelanggan = ? OR pl.Nama_Pelanggan LIKE ?"
                     + " ORDER BY (pl.Id_Pelanggan = ?) DESC, (pl.NoHP_Pelanggan = ?) DESC, pl.Id_Pelanggan LIMIT 1")) {
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, "%" + k + "%");
            ps.setString(4, k);
            ps.setString(5, k);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariResultSet(rs) : null;
            }
        }
    }

    public long count() throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM pelanggan");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    public String generateNextId() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            return KodeId.berikutnya(conn, "pelanggan", "Id_Pelanggan", "LA");
        }
    }

    /** Pelanggan baru selalu mulai dari Level 0 dengan Total_Transaksi 0. */
    public void insert(String id, String nama, String noHp) throws SQLException {
        String sql = "INSERT INTO pelanggan (Id_Pelanggan, Nama_Pelanggan, NoHP_Pelanggan, Id_Level, Total_Transaksi)"
            + " VALUES (?, ?, ?, 'L000', 0)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, noHp);
            ps.executeUpdate();
        }
    }

    /** Edit hanya nama dan no HP; level & total transaksi diatur sistem lewat pembayaran. */
    public void update(String id, String nama, String noHp) throws SQLException {
        String sql = "UPDATE pelanggan SET Nama_Pelanggan = ?, NoHP_Pelanggan = ? WHERE Id_Pelanggan = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, noHp);
            ps.setString(3, id);
            ps.executeUpdate();
        }
    }

    /**
     * Hapus pelanggan beserta seluruh riwayat transaksinya (sesuai teks pop up "Hapus Pelanggan").
     * Urutan wajib karena foreign key: detail_pesanan -> pesanan -> pelanggan.
     * Dibungkus satu transaksi: kalau satu langkah gagal, semuanya dibatalkan (rollback).
     */
    public void deleteBesertaRiwayat(String idPelanggan) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM detail_pesanan WHERE Id_Pesanan IN (SELECT Id_Pesanan FROM pesanan WHERE Id_Pelanggan = ?)")) {
                    ps.setString(1, idPelanggan);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM pesanan WHERE Id_Pelanggan = ?")) {
                    ps.setString(1, idPelanggan);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM pelanggan WHERE Id_Pelanggan = ?")) {
                    ps.setString(1, idPelanggan);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Tambah Total_Transaksi setelah pesanan dibayar, lalu naikkan level kalau ambang MinTransaksi tercapai.
     * Level hanya naik, tidak pernah turun. Dipanggil di dalam transaksi pembayaran (koneksi dari luar).
     */
    void tambahTransaksi(Connection conn, String idPelanggan, long jumlah, LevelDAO levelDAO) throws SQLException {
        long totalBaru;
        String levelLama;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT Total_Transaksi, Id_Level FROM pelanggan WHERE Id_Pelanggan = ? FOR UPDATE")) {
            ps.setString(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Pelanggan " + idPelanggan + " tidak ditemukan.");
                }
                totalBaru = rs.getLong(1) + jumlah;
                levelLama = Pelanggan.normalisasiIdLevel(rs.getString(2));
            }
        }
        String levelBaru = levelDAO.levelUntukTotal(conn, totalBaru);
        if (levelBaru.compareTo(levelLama) < 0) {
            levelBaru = levelLama;   // tidak turun level
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE pelanggan SET Total_Transaksi = ?, Id_Level = ? WHERE Id_Pelanggan = ?")) {
            ps.setLong(1, totalBaru);
            ps.setString(2, levelBaru);
            ps.setString(3, idPelanggan);
            ps.executeUpdate();
        }
    }
}
