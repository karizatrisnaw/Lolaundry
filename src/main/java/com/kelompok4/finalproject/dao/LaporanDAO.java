package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.StatusBayar;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO khusus layar Laporan (admin).
 *
 * Kenapa tidak ada tabel "laporan" di database?
 * Karena laporan bukan data master yang disimpan, melainkan hasil HITUNG dari data yang sudah ada
 * (pesanan, detail_pesanan, paket, pelanggan, level, users). Cukup SELECT + JOIN + GROUP BY,
 * tidak perlu tabel baru (kalau ada tabel laporan, datanya malah bisa basi).
 *
 * Semua query di bawah dibatasi rentang tanggal (Tanggal_Pemesanan BETWEEN dari AND sampai).
 * Kolom pendapatan / diskon hanya menghitung pesanan yang Status_Bayar-nya Sudah Dibayar.
 */
public class LaporanDAO {

    /** Satu baris rekap harian (tanpa JOIN; cukup GROUP BY tanggal di tabel pesanan). */
    public record RekapHarian(LocalDate tanggal, long jumlahPesanan, long pendapatan) { }

    /** Hasil JOIN detail_pesanan + paket + pesanan, dikelompokkan per paket. */
    public record PendapatanPaket(String namaPaket, long jumlahItem, long beratTotal, long pendapatan) { }

    /** Hasil JOIN pesanan + users, dikelompokkan per petugas. */
    public record PesananPetugas(String namaPetugas, long jumlahPesanan, long pendapatan) { }

    /** Hasil JOIN pesanan + pelanggan + level, dikelompokkan per level pelanggan. */
    public record PesananLevel(String namaLevel, long jumlahPesanan, long totalDiskon, long pendapatan) { }

    /** Satu baris transaksi: JOIN pesanan + pelanggan + users (tanpa GROUP BY). */
    public record Transaksi(String idPesanan, LocalDate tanggal, String namaPelanggan,
                            String namaPetugas, long totalBayar, StatusBayar statusBayar) { }

    // ------------------------------------------------------------------ angka ringkasan (kartu di atas tabel)

    private long angka(String sql, Object... nilai) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < nilai.length; i++) {
                ps.setObject(i + 1, nilai[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    /** Jumlah semua pesanan dalam rentang tanggal (yang belum dibayar ikut dihitung). */
    public long countByTanggal(LocalDate dari, LocalDate sampai) throws SQLException {
        return angka("SELECT COUNT(*) FROM pesanan WHERE Tanggal_Pemesanan BETWEEN ? AND ?",
            Date.valueOf(dari), Date.valueOf(sampai));
    }

    /** Pendapatan = jumlah Total_Bayar dari pesanan yang sudah dibayar dalam rentang tanggal. */
    public long sumPendapatan(LocalDate dari, LocalDate sampai) throws SQLException {
        return angka("SELECT COALESCE(SUM(Total_Bayar), 0) FROM pesanan"
                + " WHERE Status_Bayar = ? AND Tanggal_Pemesanan BETWEEN ? AND ?",
            StatusBayar.SUDAH_DIBAYAR.toDb(), Date.valueOf(dari), Date.valueOf(sampai));
    }

    /** Tanggal pesanan paling awal (untuk default filter). null kalau tabel kosong. */
    public LocalDate tanggalPertama() throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT MIN(Tanggal_Pemesanan) FROM pesanan");
             ResultSet rs = ps.executeQuery()) {
            Date d = rs.next() ? rs.getDate(1) : null;
            return d == null ? null : d.toLocalDate();
        }
    }

    /**
     * Rekap per tanggal: tanggal -> {jumlah pesanan, pendapatan (yang sudah dibayar)}.
     * Tidak perlu JOIN; cukup GROUP BY Tanggal_Pemesanan di tabel pesanan.
     */
    public Map<LocalDate, long[]> rekapPerTanggal(LocalDate dari, LocalDate sampai) throws SQLException {
        Map<LocalDate, long[]> hasil = new LinkedHashMap<>();
        String sql = "SELECT Tanggal_Pemesanan, COUNT(*),"
            + " COALESCE(SUM(CASE WHEN Status_Bayar = ? THEN Total_Bayar ELSE 0 END), 0)"
            + " FROM pesanan WHERE Tanggal_Pemesanan BETWEEN ? AND ?"
            + " GROUP BY Tanggal_Pemesanan ORDER BY Tanggal_Pemesanan";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, StatusBayar.SUDAH_DIBAYAR.toDb());
            ps.setDate(2, Date.valueOf(dari));
            ps.setDate(3, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.put(rs.getDate(1).toLocalDate(), new long[]{rs.getLong(2), rs.getLong(3)});
                }
            }
        }
        return hasil;
    }

    public List<RekapHarian> getRekapPerTanggal(LocalDate dari, LocalDate sampai) throws SQLException {
        List<RekapHarian> hasil = new ArrayList<>();
        for (Map.Entry<LocalDate, long[]> e : rekapPerTanggal(dari, sampai).entrySet()) {
            hasil.add(new RekapHarian(e.getKey(), e.getValue()[0], e.getValue()[1]));
        }
        return hasil;
    }

    // ------------------------------------------------------------------ laporan dengan JOIN

    /**
     * Pendapatan per paket.
     *
     * JOIN-nya:
     *   detail_pesanan  d  -- baris item (berat, Total_Biaya item)
     *   JOIN paket      pk ON pk.Id_Paket   = d.Id_Paket    -- ambil Nama_Paket
     *   JOIN pesanan    p  ON p.Id_Pesanan  = d.Id_Pesanan  -- filter tanggal & status bayar
     *
     * Pendapatan paket dihitung proporsional: Total_Bayar pesanan (sudah dipotong diskon)
     * dibagi ke item sesuai porsi Total_Biaya item, supaya jumlah semua paket = total pendapatan periode.
     * Hanya pesanan Sudah Dibayar yang dihitung.
     */
    public List<PendapatanPaket> pendapatanPerPaket(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql =
            "SELECT pk.Nama_Paket,"
            + " COUNT(d.Id_Detail) AS jumlah_item,"
            + " COALESCE(SUM(d.Berat_Pesanan), 0) AS berat_total,"
            + " COALESCE(SUM(CASE WHEN p.Total_Biaya = 0 THEN 0"
            + "   ELSE ROUND(p.Total_Bayar * d.Total_Biaya / p.Total_Biaya) END), 0) AS pendapatan"
            + " FROM detail_pesanan d"
            + " JOIN paket pk ON pk.Id_Paket = d.Id_Paket"
            + " JOIN pesanan p ON p.Id_Pesanan = d.Id_Pesanan"
            + " WHERE p.Tanggal_Pemesanan BETWEEN ? AND ?"
            + "   AND p.Status_Bayar = ?"
            + " GROUP BY pk.Id_Paket, pk.Nama_Paket"
            + " ORDER BY pendapatan DESC, pk.Nama_Paket";
        List<PendapatanPaket> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            ps.setString(3, StatusBayar.SUDAH_DIBAYAR.toDb());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new PendapatanPaket(
                        rs.getString("Nama_Paket"),
                        rs.getLong("jumlah_item"),
                        rs.getLong("berat_total"),
                        rs.getLong("pendapatan")));
                }
            }
        }
        return hasil;
    }

    /**
     * Pesanan per petugas.
     *
     * JOIN-nya:
     *   pesanan p
     *   JOIN users u ON u.Id_User = p.Id_User   -- ambil Nama_User (petugas / admin yang mencatat)
     *
     * Jumlah pesanan menghitung semua status bayar (kerja petugas tetap dihitung),
     * tapi kolom pendapatan hanya menjumlahkan Total_Bayar yang Sudah Dibayar.
     */
    public List<PesananPetugas> pesananPerPetugas(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql =
            "SELECT u.Nama_User,"
            + " COUNT(p.Id_Pesanan) AS jumlah_pesanan,"
            + " COALESCE(SUM(CASE WHEN p.Status_Bayar = ? THEN p.Total_Bayar ELSE 0 END), 0) AS pendapatan"
            + " FROM pesanan p"
            + " JOIN users u ON u.Id_User = p.Id_User"
            + " WHERE p.Tanggal_Pemesanan BETWEEN ? AND ?"
            + " GROUP BY u.Id_User, u.Nama_User"
            + " ORDER BY pendapatan DESC, jumlah_pesanan DESC, u.Nama_User";
        List<PesananPetugas> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, StatusBayar.SUDAH_DIBAYAR.toDb());
            ps.setDate(2, Date.valueOf(dari));
            ps.setDate(3, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new PesananPetugas(
                        rs.getString("Nama_User"),
                        rs.getLong("jumlah_pesanan"),
                        rs.getLong("pendapatan")));
                }
            }
        }
        return hasil;
    }

    /**
     * Pesanan per level pelanggan.
     *
     * JOIN-nya (dua kali, berjenjang):
     *   pesanan   p
     *   JOIN pelanggan pl ON pl.Id_Pelanggan = p.Id_Pelanggan  -- tahu pelanggan mana
     *   JOIN level     lv ON lv.Id_Level     = pl.Id_Level     -- tahu NamaLevel-nya (Level 0..3)
     *
     * Jumlah pesanan dihitung semua, sedangkan Total_Diskon (Potongan_Harga) dan pendapatan
     * hanya dari pesanan yang sudah dibayar.
     */
    public List<PesananLevel> pesananPerLevel(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql =
            "SELECT lv.NamaLevel,"
            + " COUNT(p.Id_Pesanan) AS jumlah_pesanan,"
            + " COALESCE(SUM(CASE WHEN p.Status_Bayar = ? THEN p.Potongan_Harga ELSE 0 END), 0) AS total_diskon,"
            + " COALESCE(SUM(CASE WHEN p.Status_Bayar = ? THEN p.Total_Bayar ELSE 0 END), 0) AS pendapatan"
            + " FROM pesanan p"
            + " JOIN pelanggan pl ON pl.Id_Pelanggan = p.Id_Pelanggan"
            + " JOIN level lv ON lv.Id_Level = pl.Id_Level"
            + " WHERE p.Tanggal_Pemesanan BETWEEN ? AND ?"
            + " GROUP BY lv.Id_Level, lv.NamaLevel"
            + " ORDER BY lv.Id_Level";
        List<PesananLevel> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String lunas = StatusBayar.SUDAH_DIBAYAR.toDb();
            ps.setString(1, lunas);
            ps.setString(2, lunas);
            ps.setDate(3, Date.valueOf(dari));
            ps.setDate(4, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new PesananLevel(
                        rs.getString("NamaLevel"),
                        rs.getLong("jumlah_pesanan"),
                        rs.getLong("total_diskon"),
                        rs.getLong("pendapatan")));
                }
            }
        }
        return hasil;
    }

    /**
     * Daftar transaksi (satu baris per pesanan, tidak digabung).
     *
     * JOIN-nya:
     *   pesanan   p
     *   JOIN pelanggan pl ON pl.Id_Pelanggan = p.Id_Pelanggan  -- Nama_Pelanggan
     *   JOIN users     u  ON u.Id_User       = p.Id_User       -- Nama_User (petugas)
     *
     * Semua status bayar ditampilkan (kolom Status_Bayar dibaca lewat StatusBayar.fromDb,
     * jadi typo dump lama 'Belum DIbayar' tetap dikenali). Tidak ada filter lunas,
     * karena ini daftar, bukan ringkasan pendapatan.
     */
    public List<Transaksi> daftarTransaksi(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql =
            "SELECT p.Id_Pesanan, p.Tanggal_Pemesanan, pl.Nama_Pelanggan, u.Nama_User,"
            + " p.Total_Bayar, p.Status_Bayar"
            + " FROM pesanan p"
            + " JOIN pelanggan pl ON pl.Id_Pelanggan = p.Id_Pelanggan"
            + " JOIN users u ON u.Id_User = p.Id_User"
            + " WHERE p.Tanggal_Pemesanan BETWEEN ? AND ?"
            + " ORDER BY p.Tanggal_Pemesanan DESC, p.Id_Pesanan DESC";
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Transaksi(
                        rs.getString("Id_Pesanan"),
                        rs.getDate("Tanggal_Pemesanan").toLocalDate(),
                        rs.getString("Nama_Pelanggan"),
                        rs.getString("Nama_User"),
                        rs.getLong("Total_Bayar"),
                        StatusBayar.fromDb(rs.getString("Status_Bayar"))));
                }
            }
        }
        return hasil;
    }
}
