package com.kelompok4.finalproject.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

final class KodeId {

    private KodeId() { }

    static String berikutnya(Connection conn, String tabel, String kolom, String awalan) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(" + kolom + ", ?) AS UNSIGNED)) FROM " + tabel
            + " WHERE " + kolom + " LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, awalan.length() + 1);
            ps.setString(2, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                long terbesar = rs.next() ? rs.getLong(1) : 0;
                return String.format("%s%03d", awalan, terbesar + 1);
            }
        }
    }
}
