package com.kelompok4.finalproject;

import java.sql.Connection;

import com.kelompok4.finalproject.util.Koneksi;

/**
 * Tes koneksi database (dulu ada di Main).
 * Tidak membuka jendela JavaFX. Jalankan class ini sendiri kalau mau cek MySQL.
 *
 * Koneksi memakai util/Koneksi.java (default: localhost:3306/laundry, root, password kosong).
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
