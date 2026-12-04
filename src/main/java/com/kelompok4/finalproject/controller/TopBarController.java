package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalDate;

public class TopBarController {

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
