package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.dao.PaketDAO;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Validasi;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.sql.SQLException;

/** Pop up tambah / edit paket (seragam dengan dialog pelanggan & petugas). */
public class PaketDialogController {

    @FXML private Label judulLabel;
    @FXML private TextField idField;
    @FXML private TextField namaField;
    @FXML private TextField hargaField;
    @FXML private TextField estimasiField;
    @FXML private Label errorLabel;
    @FXML private Button kembaliButton;
    @FXML private Button simpanButton;

    private final PaketDAO paketDAO = new PaketDAO();
    private Paket paket;          // null = paket baru
    private Runnable setelahSimpan;

    public static void tampilkan(Paket paket, Runnable setelahSimpan) {
        PaketDialogController c = Navigator.showPopup("paket-dialog");
        c.paket = paket;
        c.setelahSimpan = setelahSimpan;

        if (paket == null) {
            c.judulLabel.setText("Tambah Paket");
            c.simpanButton.setText("Tambah");
            try {
                c.idField.setText(c.paketDAO.generateNextId());
            } catch (SQLException e) {
                KelolaPaketController.tampilkanErrorSql("Gagal membuat ID paket baru", e);
                Navigator.closePopup();
            }
        } else {
            c.judulLabel.setText("Edit Informasi Paket");
            c.simpanButton.setText("Simpan");
            c.kembaliButton.getStyleClass().setAll("button", "btn-outline");
            c.idField.setText(paket.getId());
            c.namaField.setText(paket.getNama());
            c.hargaField.setText(Format.angka(paket.getHargaPaket()));
            c.estimasiField.setText(paket.getEstimasiTeks());
        }
    }

    @FXML
    private void handleSimpan() {
        String nama = namaField.getText().trim();
        long harga = Math.round(Format.parseAngka(hargaField.getText()));
        int estimasi = Paket.parseEstimasi(estimasiField.getText());

        String err = Validasi.wajib(nama, "Nama paket");
        if (err == null) err = Validasi.angkaPositif(hargaField.getText(), "Harga");
        if (err == null && estimasi <= 0) err = "Estimasi harus angka hari lebih dari 0 (contoh: 2 atau 2 Hari).";
        if (err != null) {
            errorLabel.setText(err);
            errorLabel.setManaged(true);
            errorLabel.setVisible(true);
            return;
        }

        try {
            if (paket == null) {
                paketDAO.insert(new Paket(idField.getText(), nama, harga, estimasi));
            } else {
                paket.setNamaPaket(nama);
                paket.setHargaPaket(harga);
                paket.setEstimasiPengerjaan(estimasi);
                paketDAO.update(paket);
            }
        } catch (SQLException e) {
            KelolaPaketController.tampilkanErrorSql("Gagal menyimpan paket", e);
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
