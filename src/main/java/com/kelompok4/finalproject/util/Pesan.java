package com.kelompok4.finalproject.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import java.sql.SQLException;

/**
 * Semua Alert di aplikasi lewat sini supaya judul dan gayanya seragam.
 */
public final class Pesan {

    private Pesan() { }

    public static void error(String judul, String isi) {
        tampil(Alert.AlertType.ERROR, judul, isi);
    }

    public static void info(String judul, String isi) {
        tampil(Alert.AlertType.INFORMATION, judul, isi);
    }

    /** Error dari database. SQLState 23xxx = melanggar kunci (data dipakai tabel lain / id kembar). */
    public static void errorSql(String judul, SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String isi;
        if (state.startsWith("23")) {
            isi = "Data ini masih dipakai di tabel lain atau id-nya sudah ada, jadi tidak bisa disimpan/dihapus.";
        } else if (state.startsWith("08")) {
            isi = "Tidak bisa terhubung ke database. Pastikan MySQL (XAMPP) sudah jalan dan database 'laundry' ada.";
        } else {
            isi = "Terjadi kesalahan database.";
        }
        error(judul, isi + "\n\nDetail: " + e.getMessage());
    }

    private static void tampil(Alert.AlertType tipe, String judul, String isi) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(judul);
        Label teks = new Label(isi);
        teks.setWrapText(true);
        teks.setMaxWidth(420);
        alert.getDialogPane().setContent(teks);
        alert.getDialogPane().setMinWidth(460);
        alert.showAndWait();
    }
}
