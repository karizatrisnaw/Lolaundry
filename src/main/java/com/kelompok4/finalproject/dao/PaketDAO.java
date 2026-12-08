package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO = Data Access Object, class yang tugasnya hanya bicara ke database.
 * Class ini mengurus tabel paket (kolom: Id_Paket, Nama_Paket, Harga_Paket, Estimasi_Pengerjaan).
 *
 * Pola yang dipakai di setiap method:
 * 1. Buka koneksi lewat Koneksi.getConnection() (file util/Koneksi.java milikmu).
 * 2. Siapkan SQL dengan tanda tanya (?) — jangan menempel nilai ke string SQL.
 * 3. Isi nilai lewat setString / setLong / setInt.
 * 4. Jalankan, baca hasilnya, tutup otomatis dengan try-with-resources.
 *
 * Kalau query gagal, SQLException dilempar ke pemanggil (controller)
 * supaya bisa ditampilkan lewat Alert.
 */
public class PaketDAO {

    /**
     * Mengubah satu baris ResultSet menjadi objek Paket.
     * Nama kolom harus sama persis dengan di dump (huruf besar/kecil dan underscore).
     */
    private Paket dariResultSet(ResultSet rs) throws SQLException {
        return new Paket(
            rs.getString("Id_Paket"),
            rs.getString("Nama_Paket"),
            rs.getLong("Harga_Paket"),
            rs.getInt("Estimasi_Pengerjaan")
        );
    }

    /**
     * Ambil semua paket, diurutkan menurut Id_Paket (PA001, PA002, ...).
     */
    public List<Paket> getAll() throws SQLException {
        // List kosong dulu; nanti diisi sambil membaca baris hasil query.
        List<Paket> hasil = new ArrayList<>();

        // Tulis nama kolom eksplisit (lebih aman daripada SELECT * kalau tabel berubah).
        String sql = "SELECT Id_Paket, Nama_Paket, Harga_Paket, Estimasi_Pengerjaan "
                   + "FROM paket ORDER BY Id_Paket";

        // try-with-resources: Connection, PreparedStatement, dan ResultSet
        // otomatis di-close di akhir blok, meskipun terjadi error.
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // rs.next() maju ke baris berikutnya; false kalau data sudah habis.
            while (rs.next()) {
                hasil.add(dariResultSet(rs));
            }
        }
        return hasil;
    }

    /**
     * Cari satu paket berdasarkan Id_Paket.
     * Mengembalikan null kalau ID itu tidak ada di tabel.
     */
    public Paket getById(String id) throws SQLException {
        String sql = "SELECT Id_Paket, Nama_Paket, Harga_Paket, Estimasi_Pengerjaan "
                   + "FROM paket WHERE Id_Paket = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Tanda tanya pertama (?) diisi dengan id. Ini aman dari SQL injection.
            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return dariResultSet(rs);
                }
                return null;
            }
        }
    }

    /**
     * Tambah baris baru. Id_Paket harus sudah diisi di objek (biasanya dari generateNextId()).
     */
    public void insert(Paket paket) throws SQLException {
        String sql = "INSERT INTO paket (Id_Paket, Nama_Paket, Harga_Paket, Estimasi_Pengerjaan) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, paket.getIdPaket());
            ps.setString(2, paket.getNamaPaket());
            // Harga di dump bertipe bigint, jadi pakai setLong (bukan setInt).
            ps.setLong(3, paket.getHargaPaket());
            // Estimasi di dump bertipe int (satuan hari), tanpa teks "Hari".
            ps.setInt(4, paket.getEstimasiPengerjaan());

            // executeUpdate dipakai untuk INSERT / UPDATE / DELETE (bukan executeQuery).
            ps.executeUpdate();
        }
    }

    /**
     * Ubah nama, harga, dan estimasi. Id_Paket tidak diganti (dipakai di WHERE).
     */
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

    /**
     * Hapus satu paket. Bisa gagal dengan SQLException jika ID itu masih dipakai
     * di tabel detail_pesanan (foreign key fk_Paket).
     */
    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM paket WHERE Id_Paket = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Membuat ID berikutnya. Pola dump: PA + 3 digit (PA001, PA002, ...).
     * Dihitung dari nomor terbesar yang sudah ada, lalu ditambah 1.
     * Kalau tabel masih kosong, hasilnya PA001. Setelah PA005, hasilnya PA006.
     */
    public String generateNextId() throws SQLException {
        // Ambil semua ID, cari angka terbesar di belakang awalan "PA".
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
                // Buang huruf, sisakan angkanya ("PA005" menjadi 5).
                String angka = id.trim().replaceAll("[^0-9]", "");
                if (!angka.isEmpty()) {
                    int n = Integer.parseInt(angka);
                    if (n > terbesar) {
                        terbesar = n;
                    }
                }
            }
        }

        // %03d artinya selalu 3 digit, tinggal nol di depan (6 menjadi 006).
        return String.format("PA%03d", terbesar + 1);
    }
}
