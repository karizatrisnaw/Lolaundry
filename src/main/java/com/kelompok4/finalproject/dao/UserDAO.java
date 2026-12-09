package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.RoleUser;
import com.kelompok4.finalproject.model.User;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    static User dariResultSet(ResultSet rs) throws SQLException {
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

    public static String denganAt(String username) {
        return "@" + User.normalisasi(username);
    }

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE Username IN (?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, denganAt(username));
            ps.setString(2, User.normalisasi(username));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = dariResultSet(rs);
                    if (u.cocok(username, password)) {
                        return u;
                    }
                }
            }
        }
        return null;
    }

    public List<User> getAllPetugas() throws SQLException {
        List<User> hasil = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE Role_User = ? ORDER BY Id_User";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, RoleUser.PETUGAS.toDb());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariResultSet(rs));
                }
            }
        }
        return hasil;
    }

    public User getById(String idUser) throws SQLException {
        String sql = "SELECT * FROM users WHERE Id_User = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariResultSet(rs) : null;
            }
        }
    }

    public boolean usernameDipakai(String username, String kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE Username = ? AND Id_User <> ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, denganAt(username));
            ps.setString(2, kecualiId == null ? "" : kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public String generateNextIdPetugas() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            return KodeId.berikutnya(conn, "users", "Id_User", "P");
        }
    }

    public void insertPetugas(User u) throws SQLException {
        if (u.getIdUser() == null || u.getIdUser().isBlank()) {
            u.setIdUser(generateNextIdPetugas());
        }
        u.setUsername(denganAt(u.getUsername()));
        u.setRoleUser(RoleUser.PETUGAS);
        String sql = "INSERT INTO users (Id_User, Username, Role_User, NoHP_User, Nama_User, Password_User, Email_User)"
            + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getIdUser());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getRoleUser().toDb());
            ps.setString(4, u.getNoHpUser());
            ps.setString(5, u.getNamaUser());
            ps.setString(6, u.getPasswordUser());
            ps.setString(7, u.getEmailUser());
            ps.executeUpdate();
        }
    }

    public void updatePetugas(User u) throws SQLException {
        u.setUsername(denganAt(u.getUsername()));
        String sql = "UPDATE users SET Username = ?, NoHP_User = ?, Nama_User = ?, Password_User = ?, Email_User = ?"
            + " WHERE Id_User = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getNoHpUser());
            ps.setString(3, u.getNamaUser());
            ps.setString(4, u.getPasswordUser());
            ps.setString(5, u.getEmailUser());
            ps.setString(6, u.getIdUser());
            ps.executeUpdate();
        }
    }

    public void deletePetugas(String idUser) throws SQLException {
        String sql = "DELETE FROM users WHERE Id_User = ? AND Role_User = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idUser);
            ps.setString(2, RoleUser.PETUGAS.toDb());
            ps.executeUpdate();
        }
    }
}
