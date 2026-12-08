package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Session;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

/**
 * Sidebar yang dipakai di semua layar.
 * Menu admin dan petugas berbeda, sesuai desain Figma.
 */
public class SidebarController {

    @FXML private VBox menuBox;

    /** Data satu menu: teks, ikon, dan nama file FXML tujuannya. */
    private record Menu(String teks, String ikon, String halaman) { }

    private static final Menu[] MENU_ADMIN = {
        new Menu("Dashboard", "home", "dashboard-admin"),
        new Menu("Kelola Paket", "box", "kelola-paket"),
        new Menu("Kelola Petugas", "employee", "kelola-petugas"),
        new Menu("Kelola Pelanggan", "people-40", "kelola-pelanggan"),
        new Menu("Daftar Pesanan", "list-person-40", "daftar-pesanan"),
        new Menu("Laporan", "note-pencil", "laporan"),
    };

    private static final Menu[] MENU_PETUGAS = {
        new Menu("Dashboard", "home", "dashboard-petugas"),
        new Menu("Kelola Pelanggan", "people", "kelola-pelanggan"),
        new Menu("Pesanan Baru", "task-add", "pesanan-baru"),
        new Menu("Daftar & Kelola\nPesanan", "list-person", "daftar-pesanan"),
        new Menu("Pembayaran", "money-bag", "pembayaran"),
    };

    @FXML
    private void initialize() {
        Menu[] daftarMenu = Session.isAdmin() ? MENU_ADMIN : MENU_PETUGAS;
        for (Menu menu : daftarMenu) {
            Button tombol = new Button(menu.teks());
            tombol.getStyleClass().add("menu-item");
            tombol.setUserData(menu.halaman());

            ImageView ikon = new ImageView(new Image(
                getClass().getResourceAsStream("/com/kelompok4/finalproject/images/" + menu.ikon() + ".png")));
            ikon.setFitWidth(40);
            ikon.setFitHeight(40);
            ikon.setPreserveRatio(true);
            tombol.setGraphic(ikon);

            tombol.setOnAction(e -> Navigator.goTo(menu.halaman()));
            menuBox.getChildren().add(tombol);
        }
    }

    /** Menandai menu yang sedang dibuka (warna latar lebih terang). */
    public void setActive(String halaman) {
        for (var node : menuBox.getChildren()) {
            node.getStyleClass().remove("active");
            if (halaman.equals(node.getUserData())) {
                node.getStyleClass().add("active");
            }
        }
    }

    @FXML
    private void handleLogout() {
        ConfirmController.tanyaLogout();
    }
}
