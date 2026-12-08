package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.exception.DataAccessException;
import com.kelompok4.finalproject.model.RoleUser;
import com.kelompok4.finalproject.model.User;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** 
 * Akses tabel users (admin dan petugas dalam satu tabel).
 */
public class UserDAO {

    // 1. Mengubah satu baris hasil query (ResultSet) menjadi objek User
    private User fromResultSet(ResultSet rs) throws SQLException {
        return new User(
            rs.getString("Id_User"),
            rs.getString("Username"),
            RoleUser.fromDb(rs.getString("Role_User")),
            rs.getString("NoHP_User"),
            rs.getString("Nama_User"),
            rs.getString("Password_User"),
            rs.getString("Email_User")
        );
    }

    // 2. Mengambil semua data user
    public List<User> getAll() {
        List<User> hasil = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY Id_User";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(fromResultSet(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengambil data user", e);
        }

        return hasil;
    }

    // 3. Mencari satu user berdasarkan Id_User
    public User findById(String idUser) {
        String sql = "SELECT * FROM users WHERE Id_User = ?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mencari user dengan ID: " + idUser, e);
        }

        return null;
    }

    // 4. Login: mencocokkan Username (dengan atau tanpa @) dan Password_User
    public User login(String username, String password) {
        String bersih = User.normalisasi(username);
        String sql = "SELECT * FROM users WHERE (Username = ? OR Username = ?) AND Password_User = ?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, bersih);
            ps.setString(2, "@" + bersih);
            ps.setString(3, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal melakukan proses login", e);
        }

        return null;
    }

    // 5. Menambah data user baru
    public void insert(User user) {
        String sql = "INSERT INTO users (Id_User, Username, Role_User, NoHP_User, Nama_User, Password_User, Email_User) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, user.getIdUser());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getRoleUser().toDb());
            ps.setString(4, user.getNoHpUser());
            ps.setString(5, user.getNamaUser());
            ps.setString(6, user.getPasswordUser());
            ps.setString(7, user.getEmailUser());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menambahkan data user", e);
        }
    }

    // 6. Mengubah data user yang sudah ada
    public void update(User user) {
        String sql = "UPDATE users SET Username = ?, Role_User = ?, NoHP_User = ?, "
                   + "Nama_User = ?, Password_User = ?, Email_User = ? WHERE Id_User = ?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getRoleUser().toDb());
            ps.setString(3, user.getNoHpUser());
            ps.setString(4, user.getNamaUser());
            ps.setString(5, user.getPasswordUser());
            ps.setString(6, user.getEmailUser());
            ps.setString(7, user.getIdUser());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengubah data user", e);
        }
    }

    // 7. Menghapus data user berdasarkan Id_User
    public void delete(String idUser) {
        String sql = "DELETE FROM users WHERE Id_User = ?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, idUser);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Gagal menghapus data user", e);
        }
    }
}