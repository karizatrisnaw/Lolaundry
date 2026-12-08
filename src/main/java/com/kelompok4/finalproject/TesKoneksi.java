package com.kelompok4.finalproject;

import java.sql.Connection;

import com.kelompok4.finalproject.util.Koneksi;


public class TesKoneksi {
    public static void main(String[] args) {
        try (Connection c = Koneksi.getConnection()) {
            boolean ok = c != null && !c.isClosed();
            System.out.println("Koneksi berhasil: " + ok);
        } catch (Exception e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
