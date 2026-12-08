package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.dao.PelangganDAO;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Pesan;
import com.kelompok4.finalproject.util.Validasi;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.sql.SQLException;

/** Pop up tambah / edit pelanggan. */
public class PelangganDialogController {

    @FXML private Label judulLabel;
    @FXML private TextField idField;
    @FXML private TextField hpField;
    @FXML private TextField namaField;
    @FXML private TextField levelField;
    @FXML private Label errorLabel;
    @FXML private Button kembaliButton;
    @FXML private Button simpanButton;

    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private Pelanggan pelanggan;   // null = mode tambah
    private Runnable setelahSimpan;

    /** pelanggan == null berarti menambah pelanggan baru. */
    public static void tampilkan(Pelanggan pelanggan, Runnable setelahSimpan) {
        PelangganDialogController c = Navigator.showPopup("pelanggan-dialog");
        c.pelanggan = pelanggan;
        c.setelahSimpan = setelahSimpan;

        if (pelanggan == null) {
            try {
                c.idField.setText(c.pelangganDAO.generateNextId());
            } catch (SQLException e) {
                c.idField.setText("(otomatis)");
            }
            c.levelField.setText("Level 0");
        } else {
            c.judulLabel.setText("Edit Informasi Pelanggan");
            c.simpanButton.setText("Simpan");
            c.kembaliButton.getStyleClass().setAll("button", "btn-outline");
            c.idField.setText(pelanggan.getId());
            c.hpField.setText(pelanggan.getNoHp());
            c.namaField.setText(pelanggan.getNama());
            c.levelField.setText("Level " + pelanggan.getNomorLevel());
        }
    }

    @FXML
    private void handleSimpan() {
        String nama = namaField.getText().trim();
        String hp = hpField.getText().trim();
        String err = Validasi.wajib(nama, "Nama pelanggan");
        if (err == null) err = Validasi.noHp(hp);
        if (err != null) {
            errorLabel.setText(err);
            errorLabel.setManaged(true);
            errorLabel.setVisible(true);
            return;
        }

        try {
            if (pelanggan == null) {
                // id dibuat ulang saat simpan supaya tidak bentrok kalau ada yang menambah bersamaan
                pelangganDAO.insert(pelangganDAO.generateNextId(), nama, hp);
            } else {
                pelangganDAO.update(pelanggan.getId(), nama, hp);
                pelanggan.setNama(nama);
                pelanggan.setNoHp(hp);
            }
        } catch (SQLException e) {
            Pesan.errorSql("Gagal menyimpan pelanggan", e);
            return;
        }
        Navigator.closePopup();
        setelahSimpan.run();
    }

    @FXML
    private void handleKembali() {
        Navigator.closePopup();
    }
}
