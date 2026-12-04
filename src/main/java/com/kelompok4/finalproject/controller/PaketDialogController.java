package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Pop up "Form Paket" untuk menambah / mengubah / menghapus paket. */
public class PaketDialogController {

    @FXML private Label judulLabel;
    @FXML private TextField namaField;
    @FXML private TextField hargaField;
    @FXML private TextField estimasiField;
    @FXML private TextField idField;
    @FXML private Button simpanButton;
    @FXML private Button hapusButton;
    @FXML private Label errorLabel;

    private Paket paket;          // null = paket baru
    private Runnable setelahSimpan;

    public static void tampilkan(Paket paket, Runnable setelahSimpan) {
        PaketDialogController c = Navigator.showPopup("paket-dialog");
        c.paket = paket;
        c.setelahSimpan = setelahSimpan;

        if (paket == null) {
            c.idField.setText(DataStore.getInstance().idPaketBaru());
            c.hapusButton.setDisable(true);
        } else {
            c.simpanButton.setText("Ubah");
            c.namaField.setText(paket.getNama());
            c.hargaField.setText(Format.angka(paket.getHargaPaket()));
            c.estimasiField.setText(paket.getEstimasiTeks());
            c.idField.setText(paket.getId());
        }
    }

    @FXML
    private void handleSimpan() {
        String nama = namaField.getText().trim();
        long harga = Math.round(Format.parseAngka(hargaField.getText()));
        int estimasi = Paket.parseEstimasi(estimasiField.getText());

        if (nama.isEmpty() || harga <= 0 || estimasi <= 0) {
            errorLabel.setText("Isi nama, harga, dan estimasi (contoh: 2 atau 2 Hari).");
            return;
        }

        if (paket == null) {
            DataStore.getInstance().getPaketList().add(new Paket(idField.getText(), nama, harga, estimasi));
        } else {
            paket.setNamaPaket(nama);
            paket.setHargaPaket(harga);
            paket.setEstimasiPengerjaan(estimasi);
        }
        Navigator.closePopup();
        setelahSimpan.run();
    }

    @FXML
    private void handleHapus() {
        if (paket != null) {
            DataStore.getInstance().getPaketList().remove(paket);
        }
        Navigator.closePopup();
        setelahSimpan.run();
    }

    @FXML
    private void handleBersihkan() {
        namaField.clear();
        hargaField.clear();
        estimasiField.clear();
        errorLabel.setText("");
    }

    @FXML
    private void handleKembali() {
        Navigator.closePopup();
    }
}
