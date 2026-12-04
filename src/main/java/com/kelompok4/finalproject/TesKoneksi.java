package com.kelompok4.finalproject;

import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;

/**
 * Tes koneksi database (dulu ada di Main).
 * Tidak membuka jendela JavaFX. Jalankan class ini sendiri kalau mau cek MySQL.
 *
 * Koneksi memakai util.Koneksi milikmu (file itu tidak ikut di zip frontend,
 * supaya tidak menimpa punya kamu).
 */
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
