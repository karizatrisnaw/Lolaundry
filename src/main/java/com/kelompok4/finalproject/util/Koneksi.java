package com.kelompok4.finalproject.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu-satunya tempat pengaturan koneksi MySQL.
 * Semua DAO memanggil Koneksi.getConnection() lalu menutupnya sendiri (try-with-resources).
 *
 * Default XAMPP: database laundry, user root, password kosong.
 * Kalau punyamu beda, cukup ubah tiga konstanta di bawah.
 */
public final class Koneksi {

    private static final String URL = "jdbc:mysql://localhost:3306/laundry";
    private static final String USER = "root";
    private static final String PASSWORD = "578goodluck";

    private Koneksi() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
