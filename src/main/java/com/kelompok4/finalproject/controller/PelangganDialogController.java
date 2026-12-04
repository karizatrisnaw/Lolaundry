package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.util.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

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

    private Pelanggan pelanggan;   // null = mode tambah
    private Runnable setelahSimpan;

    /** pelanggan == null berarti menambah pelanggan baru. */
    public static void tampilkan(Pelanggan pelanggan, Runnable setelahSimpan) {
        PelangganDialogController c = Navigator.showPopup("pelanggan-dialog");
        c.pelanggan = pelanggan;
        c.setelahSimpan = setelahSimpan;

        if (pelanggan == null) {
            c.idField.setText(DataStore.getInstance().idPelangganBaru());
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
        if (nama.isEmpty() || hp.isEmpty()) {
            errorLabel.setText("Nama dan No. HP wajib diisi.");
            errorLabel.setManaged(true);
            errorLabel.setVisible(true);
            return;
        }

        if (pelanggan == null) {
            DataStore store = DataStore.getInstance();
            store.getPelangganList().add(new Pelanggan(idField.getText(), nama, hp, store.cariLevel("L000"), 0));
        } else {
            pelanggan.setNama(nama);
            pelanggan.setNoHp(hp);
        }
        Navigator.closePopup();
        setelahSimpan.run();
    }

    @FXML
    private void handleKembali() {
        Navigator.closePopup();
    }
}
