package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalDate;

public class TopBarController {

    @FXML private Label titleLabel;
    @FXML private Label dateLabel;
    @FXML private Label userLabel;

    private Runnable aksiMenu;

    @FXML
    private void initialize() {
        dateLabel.setText(Format.tanggalPanjang(LocalDate.now()));
        if (Session.getPengguna() != null) {
            userLabel.setText(Session.getPengguna().getPeran());
        }
    }

    /** Ganti judul utama dengan nama fitur dan sembunyikan label tanggal (untuk halaman selain dashboard). */
    public void setJudulFitur(String judul) {
        if (titleLabel != null) {
            titleLabel.setText(judul);
        }
        if (dateLabel != null) {
            dateLabel.setVisible(false);
            dateLabel.setManaged(false);
        }
    }

    /** Dipanggil oleh dashboard supaya tombol ☰ bisa membuka/menutup sidebar. */
    public void setOnMenu(Runnable aksi) {
        this.aksiMenu = aksi;
    }

    @FXML
    private void handleMenu() {
        if (aksiMenu != null) {
            aksiMenu.run();
        }
    }
}
