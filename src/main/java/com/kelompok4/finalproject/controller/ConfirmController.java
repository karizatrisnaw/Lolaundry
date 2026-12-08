package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

/** Pop up konfirmasi "Ya / Batal" yang bisa dipakai ulang. */
public class ConfirmController {

    @FXML private VBox box;
    @FXML private HBox contentRow;
    @FXML private VBox textBox;
    @FXML private HBox buttonRow;
    @FXML private StackPane iconBox;
    @FXML private ImageView iconView;
    @FXML private Label titleLabel;
    @FXML private Label messageLabel;
    @FXML private Button okButton;

    private Runnable aksiOk;

    /** Pop up hapus (ikon peringatan merah di kiri). */
    public static void tanyaHapus(String judul, String pesan, String teksTombol, Runnable aksiOk) {
        ConfirmController c = Navigator.showPopup("confirm-dialog");
        c.iconView.setImage(gambar("warning"));
        c.titleLabel.setText(judul);
        c.messageLabel.setText(pesan);
        c.okButton.setText(teksTombol);
        c.aksiOk = aksiOk;
    }

    /** Pop up peringatan / error satu tombol ("Tutup") dengan ikon lebih besar & aksen menarik. */
    public static void peringatan(String judul, String pesan) {
        ConfirmController c = Navigator.showPopup("confirm-dialog");
        c.iconBox.getStyleClass().add("warning-accent");
        c.iconBox.setMinSize(56, 56);
        c.iconBox.setPrefSize(56, 56);
        c.iconBox.setMaxSize(56, 56);
        c.iconView.setFitWidth(34);
        c.iconView.setFitHeight(34);
        c.iconView.setImage(gambar("warning"));
        c.contentRow.setAlignment(Pos.CENTER_LEFT);
        c.contentRow.setSpacing(16);
        c.titleLabel.setText(judul);
        c.messageLabel.setText(pesan);
        c.okButton.setVisible(false);
        c.okButton.setManaged(false);
    }

    /** Pop up peringatan terpusat di atas modal lain (seragam dengan desain pop-up Logout). */
    public static void peringatanTengah(String judul, String pesan) {
        tampilTengah("warning", judul, pesan);
    }

    /** Pop up info terpusat di atas modal lain. */
    public static void infoTengah(String judul, String pesan) {
        tampilTengah("stat-check", judul, pesan);
    }

    private static void tampilTengah(String ikon, String judul, String pesan) {
        ConfirmController c = Navigator.pushPopup("confirm-dialog");
        c.box.getStyleClass().add("logout");
        c.box.setPrefWidth(435);
        c.box.setAlignment(Pos.CENTER);

        c.contentRow.getChildren().clear();
        c.iconBox.getStyleClass().remove("icon-box");
        c.iconView.setFitWidth(52);
        c.iconView.setFitHeight(52);
        c.iconView.setImage(gambar(ikon));
        c.textBox.setAlignment(Pos.CENTER);
        c.textBox.setSpacing(6);
        c.textBox.getChildren().add(0, c.iconBox);
        c.contentRow.getChildren().add(c.textBox);
        c.messageLabel.setTextAlignment(TextAlignment.CENTER);

        c.titleLabel.setText(judul);
        c.messageLabel.setText(pesan);
        c.okButton.setVisible(false);
        c.okButton.setManaged(false);
        c.buttonRow.setAlignment(Pos.CENTER);
    }

    /** Pop up logout (ikon pintu ungu di tengah, sesuai Figma 139:868). */
    public static void tanyaLogout() {
        ConfirmController c = Navigator.showPopup("confirm-dialog");
        c.box.getStyleClass().add("logout");
        c.box.setPrefWidth(435);
        c.box.setAlignment(Pos.CENTER);

        // susun ulang: ikon di atas, teks di tengah
        c.contentRow.getChildren().clear();
        c.iconBox.getStyleClass().remove("icon-box");
        c.iconView.setFitWidth(55);
        c.iconView.setFitHeight(47);
        c.iconView.setImage(gambar("logout-door"));
        c.textBox.setAlignment(Pos.CENTER);
        c.textBox.getChildren().add(0, c.iconBox);
        c.contentRow.getChildren().add(c.textBox);
        c.messageLabel.setTextAlignment(TextAlignment.CENTER);

        c.titleLabel.setText("Yakin Ingin Logout?");
        c.messageLabel.setText("Anda akan keluar dari akun Lolaundry. Pastikan semua aktivitas telah selesai sebelum melanjutkan.");
        c.okButton.setText("Logout");
        c.buttonRow.setAlignment(Pos.CENTER_RIGHT);
        c.aksiOk = () -> {
            Session.logout();
            Navigator.goTo("login");
        };
    }

    private static Image gambar(String nama) {
        return new Image(ConfirmController.class.getResourceAsStream("/com/kelompok4/finalproject/images/" + nama + ".png"));
    }

    @FXML
    private void handleOk() {
        Navigator.closePopup();
        if (aksiOk != null) {
            aksiOk.run();
        }
    }

    @FXML
    private void handleBatal() {
        Navigator.closePopup();
    }
}
