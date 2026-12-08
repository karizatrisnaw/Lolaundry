package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.dao.UserDAO;
import com.kelompok4.finalproject.model.RoleUser;
import com.kelompok4.finalproject.model.User;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Pesan;
import com.kelompok4.finalproject.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.sql.SQLException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private ImageView eyeImage;
    @FXML private Button togglePasswordButton;
    @FXML private Label errorLabel;

    private Image mataTertutup;
    private Image mataTerbuka;
    private boolean passwordTerlihat;

    @FXML
    private void initialize() {
        var closedStream = LoginController.class.getResourceAsStream("/com/kelompok4/finalproject/images/eye-closed.png");
        if (closedStream == null) {
            closedStream = Thread.currentThread().getContextClassLoader().getResourceAsStream("com/kelompok4/finalproject/images/eye-closed.png");
        }
        mataTertutup = new Image(closedStream);

        var openStream = LoginController.class.getResourceAsStream("/com/kelompok4/finalproject/images/eye.png");
        if (openStream == null) {
            openStream = Thread.currentThread().getContextClassLoader().getResourceAsStream("com/kelompok4/finalproject/images/eye.png");
        }
        mataTerbuka = new Image(openStream);
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        aturTampilanPassword(false);
    }

    @FXML
    private void togglePassword() {
        aturTampilanPassword(!passwordTerlihat);
    }

    private void aturTampilanPassword(boolean terlihat) {
        passwordTerlihat = terlihat;
        passwordVisibleField.setVisible(terlihat);
        passwordVisibleField.setManaged(terlihat);
        passwordField.setVisible(!terlihat);
        passwordField.setManaged(!terlihat);
        if (eyeImage != null) {
            eyeImage.setImage(terlihat ? mataTerbuka : mataTertutup);
        }
        TextField aktif = terlihat ? passwordVisibleField : passwordField;
        aktif.requestFocus();
        aktif.positionCaret(aktif.getText() == null ? 0 : aktif.getText().length());
    }

    @FXML
    private void handleMasuk() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            tampilkanError("Username dan password wajib diisi.");
            return;
        }

        User pengguna;
        try {
            pengguna = new UserDAO().login(username, password);
        } catch (SQLException e) {
            Pesan.errorSql("Gagal login", e);
            return;
        }
        if (pengguna == null) {
            tampilkanError("Username atau password salah.");
            return;
        }

        Session.setPengguna(pengguna);
        if (pengguna.getRoleUser() == RoleUser.ADMIN) {
            Navigator.goTo("dashboard-admin");
        } else {
            Navigator.goTo("dashboard-petugas");
        }
    }

    private void tampilkanError(String pesan) {
        errorLabel.setText(pesan);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
