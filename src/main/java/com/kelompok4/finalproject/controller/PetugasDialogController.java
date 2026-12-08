package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.dao.UserDAO;
import com.kelompok4.finalproject.model.RoleUser;
import com.kelompok4.finalproject.model.User;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Pesan;
import com.kelompok4.finalproject.util.TableHelper;
import com.kelompok4.finalproject.util.Validasi;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

import java.sql.SQLException;

/**
 * Pop up tambah / edit petugas.
 * Di tabel Kelola Petugas password tidak ditampilkan lagi; password hanya ada di form ini, disamarkan.
 */
public class PetugasDialogController {

    @FXML private Label judulLabel;
    @FXML private TextField idField;
    @FXML private TextField namaField;
    @FXML private TextField usernameField;
    @FXML private TextField hpField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private ImageView mataImage;
    @FXML private Label errorLabel;
    @FXML private Button kembaliButton;
    @FXML private Button simpanButton;

    private final UserDAO userDAO = new UserDAO();
    private User petugas;              // null = mode tambah
    private Runnable setelahSimpan;
    private boolean passwordTerlihat;

    /** petugas == null berarti menambah petugas baru. */
    public static void tampilkan(User petugas, Runnable setelahSimpan) {
        PetugasDialogController c = Navigator.showPopup("petugas-dialog");
        c.petugas = petugas;
        c.setelahSimpan = setelahSimpan;
        c.passwordTerlihat = false;
        c.passwordField.setVisible(true);
        c.passwordField.setManaged(true);
        c.passwordVisibleField.setVisible(false);
        c.passwordVisibleField.setManaged(false);
        c.mataImage.setImage(TableHelper.gambar("eye-closed"));

        if (petugas == null) {
            try {
                c.idField.setText(c.userDAO.generateNextIdPetugas());
            } catch (SQLException e) {
                c.idField.setText("(otomatis)");
            }
        } else {
            c.judulLabel.setText("Edit Informasi Petugas");
            c.simpanButton.setText("Simpan");
            c.kembaliButton.getStyleClass().setAll("button", "btn-outline");
            c.idField.setText(petugas.getIdUser());
            c.namaField.setText(petugas.getNamaUser());
            c.usernameField.setText(petugas.getUsername());
            c.hpField.setText(petugas.getNoHpUser());
            c.emailField.setText(petugas.getEmailUser());
            c.passwordField.setText(petugas.getPasswordUser());
        }
    }

    @FXML
    private void initialize() {
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
    }

    @FXML
    private void togglePassword() {
        passwordTerlihat = !passwordTerlihat;
        passwordVisibleField.setVisible(passwordTerlihat);
        passwordVisibleField.setManaged(passwordTerlihat);
        passwordField.setVisible(!passwordTerlihat);
        passwordField.setManaged(!passwordTerlihat);
        mataImage.setImage(TableHelper.gambar(passwordTerlihat ? "eye" : "eye-closed"));
    }

    @FXML
    private void handleSimpan() {
        String nama = namaField.getText().trim();
        String username = usernameField.getText().trim();
        String hp = hpField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        String err = Validasi.wajib(nama, "Nama petugas");
        if (err == null) err = Validasi.username(username);
        if (err == null) err = Validasi.noHp(hp);
        if (err == null) err = Validasi.email(email);
        if (err == null) err = Validasi.password(password);
        if (err != null) {
            tampilkanError(err);
            return;
        }

        try {
            String idSendiri = petugas == null ? null : petugas.getIdUser();
            if (userDAO.usernameDipakai(username, idSendiri)) {
                tampilkanError("Username " + UserDAO.denganAt(username) + " sudah dipakai.");
                return;
            }
            if (petugas == null) {
                userDAO.insertPetugas(new User(null, username, RoleUser.PETUGAS, hp, nama, password, email));
            } else {
                petugas.setNamaUser(nama);
                petugas.setUsername(username);
                petugas.setNoHpUser(hp);
                petugas.setEmailUser(email);
                petugas.setPasswordUser(password);
                userDAO.updatePetugas(petugas);
            }
        } catch (SQLException e) {
            Pesan.errorSql("Gagal menyimpan petugas", e);
            return;
        }
        Navigator.closePopup();
        setelahSimpan.run();
    }

    private void tampilkanError(String pesan) {
        errorLabel.setText(pesan);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
    }

    @FXML
    private void handleKembali() {
        Navigator.closePopup();
    }
}
