package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.model.StatusBayar;
import com.kelompok4.finalproject.model.StatusPesanan;
import com.kelompok4.finalproject.model.User;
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
 * Tabel pesanan (JOIN pelanggan, level, users) + detail_pesanan.
 * Id pesanan: PS001, PS002, ...
 *
 * Yang paling penting di sini: insert() menyimpan pesanan DAN semua detailnya dalam SATU transaksi.
 * Kalau salah satu detail gagal, pesanan ikut dibatalkan (rollback), jadi tidak ada pesanan tanpa isi.
 */
public class PesananDAO {

    private final DetailPesananDAO detailDAO = new DetailPesananDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final LevelDAO levelDAO = new LevelDAO();

    private static final String SELECT =
        "SELECT ps.*, " + PelangganDAO.KOLOM + ","
        + " u.Id_User AS U_Id, u.Username, u.Role_User, u.NoHP_User, u.Nama_User, u.Password_User, u.Email_User"
        + " FROM pesanan ps"
        + " LEFT JOIN pelanggan pl ON pl.Id_Pelanggan = ps.Id_Pelanggan"
        + " LEFT JOIN level lv ON lv.Id_Level = pl.Id_Level"
        + " LEFT JOIN users u ON u.Id_User = ps.Id_User";

    private static final String URUT = " ORDER BY ps.Tanggal_Pemesanan DESC, ps.Id_Pesanan DESC";

    private Pesanan dariResultSet(ResultSet rs) throws SQLException {
        Pelanggan pelanggan = rs.getString("Id_Pelanggan") == null ? null : PelangganDAO.dariResultSet(rs);
        User user = rs.getString("U_Id") == null ? null : UserDAO.dariResultSet(rs);
        Pesanan p = new Pesanan(rs.getString("Id_Pesanan"), pelanggan, user, rs.getDate("Tanggal_Pemesanan").toLocalDate());
        p.setStatusPesanan(StatusPesanan.fromDb(rs.getString("Status_Pesanan")));
        p.setCatatan(rs.getString("Catatan"));
        p.setTotalBiaya(rs.getLong("Total_Biaya"));
        p.setPotonganHarga(rs.getLong("Potongan_Harga"));
        p.setTotalBayar(rs.getLong("Total_Bayar"));
        p.setStatusBayar(StatusBayar.fromDb(rs.getString("Status_Bayar")));
        return p;
    }

    /** Jalankan query pesanan, lalu tempelkan detailnya. */
    private List<Pesanan> query(String where, Object... nilai) throws SQLException {
        Map<String, Pesanan> hasil = new LinkedHashMap<>();
        try (Connection conn = Koneksi.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(SELECT + where + URUT)) {
                for (int i = 0; i < nilai.length; i++) {
                    ps.setObject(i + 1, nilai[i]);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Pesanan p = dariResultSet(rs);
                        hasil.put(p.getIdPesanan(), p);
                    }
                }
            }
            if (hasil.size() == 1) {
                Pesanan p = hasil.values().iterator().next();
                detailDAO.getByPesanan(conn, p.getIdPesanan()).forEach(p::tambahDetail);
            } else if (!hasil.isEmpty()) {
                Map<String, List<DetailPesanan>> semua = detailDAO.getSemuaPerPesanan(conn);
                for (Pesanan p : hasil.values()) {
                    semua.getOrDefault(p.getIdPesanan(), List.of()).forEach(p::tambahDetail);
                }
            }
        }
        return new ArrayList<>(hasil.values());
    }

    /** Semua pesanan, terbaru di atas. */
    public List<Pesanan> getAll() throws SQLException {
        return query("");
    }

    public Pesanan getById(String idPesanan) throws SQLException {
        if (idPesanan == null || idPesanan.isBlank()) {
            return null;
        }
        List<Pesanan> hasil = query(" WHERE ps.Id_Pesanan = ?", idPesanan.trim());
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    /** Pesanan dengan tanggal di antara dari..sampai (termasuk kedua tanggal). */
    public List<Pesanan> getByTanggal(LocalDate dari, LocalDate sampai) throws SQLException {
        return query(" WHERE ps.Tanggal_Pemesanan BETWEEN ? AND ?", Date.valueOf(dari), Date.valueOf(sampai));
    }

    public String generateNextId() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            return KodeId.berikutnya(conn, "pesanan", "Id_Pesanan", "PS");
        }
    }

    /**
     * Simpan pesanan baru + semua detailnya dalam satu transaksi.
     * Id pesanan dan id detail dibuat otomatis di dalam transaksi lalu diisikan ke objek.
     */
    public void insert(Pesanan p) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String id = KodeId.berikutnya(conn, "pesanan", "Id_Pesanan", "PS");
                String sql = "INSERT INTO pesanan (Id_Pesanan, Id_Pelanggan, Tanggal_Pemesanan, Status_Pesanan, Catatan,"
                    + " Total_Biaya, Potongan_Harga, Total_Bayar, Status_Bayar, Id_User) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, id);
                    ps.setString(2, p.getIdPelanggan());
                    ps.setDate(3, Date.valueOf(p.getTanggalPemesanan()));
                    ps.setString(4, p.getStatusPesanan().toDb());
                    ps.setString(5, p.getCatatan());
                    ps.setLong(6, p.getTotalBiaya());
                    ps.setLong(7, p.getPotonganHarga());
                    ps.setLong(8, p.getTotalBayar());
                    ps.setString(9, p.getStatusBayar().toDb());
                    ps.setString(10, p.getIdUser());
                    ps.executeUpdate();
                }
                for (DetailPesanan d : p.getDetailPesanan()) {
                    d.setIdPesanan(id);
                    detailDAO.insert(conn, d);
                }
                conn.commit();
                p.setIdPesananDariDatabase(id);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Hapus pesanan yang masih Belum Dibayar beserta detailnya (dipakai saat pengguna kembali
     * dari halaman Pembayaran ke form Pesanan Baru untuk mengedit ulang draft).
     */
    public void deleteBelumDibayar(String idPesanan) throws SQLException {
        if (idPesanan == null || idPesanan.isBlank()) {
            return;
        }
        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean bolehHapus;
                try (PreparedStatement cek = conn.prepareStatement(
                        "SELECT 1 FROM pesanan WHERE Id_Pesanan = ? AND Status_Bayar <> ?")) {
                    cek.setString(1, idPesanan);
                    cek.setString(2, StatusBayar.SUDAH_DIBAYAR.toDb());
                    try (ResultSet rs = cek.executeQuery()) {
                        bolehHapus = rs.next();
                    }
                }
                if (bolehHapus) {
                    try (PreparedStatement delDetail = conn.prepareStatement(
                            "DELETE FROM detail_pesanan WHERE Id_Pesanan = ?")) {
                        delDetail.setString(1, idPesanan);
                        delDetail.executeUpdate();
                    }
                    try (PreparedStatement delPesanan = conn.prepareStatement(
                            "DELETE FROM pesanan WHERE Id_Pesanan = ? AND Status_Bayar <> ?")) {
                        delPesanan.setString(1, idPesanan);
                        delPesanan.setString(2, StatusBayar.SUDAH_DIBAYAR.toDb());
                        delPesanan.executeUpdate();
                    }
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

    public void updateStatus(String idPesanan, StatusPesanan status) throws SQLException {
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE pesanan SET Status_Pesanan = ? WHERE Id_Pesanan = ?")) {
            ps.setString(1, status.toDb());
            ps.setString(2, idPesanan);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Pesanan " + idPesanan + " tidak ditemukan.");
            }
        }
    }

    /**
     * Tandai pesanan lunas + tambah Total_Transaksi pelanggan (dan naik level kalau ambangnya tercapai).
     * Dua tabel diubah, jadi satu transaksi. Hanya mengubah pesanan yang masih Belum Dibayar,
     * supaya pesanan yang sama tidak bisa dibayar dua kali.
     */
    public void updateBayar(Pesanan p) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int baris;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE pesanan SET Status_Bayar = ? WHERE Id_Pesanan = ? AND Status_Bayar <> ?")) {
                    ps.setString(1, StatusBayar.SUDAH_DIBAYAR.toDb());
                    ps.setString(2, p.getIdPesanan());
                    ps.setString(3, StatusBayar.SUDAH_DIBAYAR.toDb());
                    baris = ps.executeUpdate();
                }
                if (baris == 0) {
                    throw new SQLException("Pesanan " + p.getIdPesanan() + " tidak ditemukan atau sudah lunas.");
                }
                if (p.getIdPelanggan() != null) {
                    pelangganDAO.tambahTransaksi(conn, p.getIdPelanggan(), p.getTotalBayar(), levelDAO);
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

    // ------------------------------------------------------------------ angka ringkasan dashboard (laporan pindah ke LaporanDAO)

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



    public long countByStatus(StatusPesanan status) throws SQLException {
        return angka("SELECT COUNT(*) FROM pesanan WHERE Status_Pesanan = ?", status.toDb());
    }

    public long countBelumSelesai() throws SQLException {
        return angka("SELECT COUNT(*) FROM pesanan WHERE Status_Pesanan <> ?", StatusPesanan.SELESAI.toDb());
    }

    public long countBelumBayar() throws SQLException {
        return angka("SELECT COUNT(*) FROM pesanan WHERE Status_Bayar <> ?", StatusBayar.SUDAH_DIBAYAR.toDb());
    }
}
