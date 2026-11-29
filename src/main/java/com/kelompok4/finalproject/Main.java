package com.kelompok4.finalproject;

import java.sql.Connection;
import java.sql.SQLException;

import com.kelompok4.finalproject.util.Koneksi;

public class Main {
    public static void main(String[] args) {
        try (Connection con = Koneksi.getConnection()) {
            System.out.println("Berhasil terhubung ke database: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        }
    }
}