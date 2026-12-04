package com.kelompok4.finalproject.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;

/**
 * Mengatur perpindahan layar dan pop up.
 *
 * Semua layar ditaruh di dalam satu StackPane (root). Pop up ditampilkan
 * di atas layar yang sedang aktif, dan layar di belakangnya dibuat blur
 * seperti di desain Figma.
 */
public final class Navigator {
    private static StackPane root;
    private static Node halamanAktif;
    private static Node lapisanPopup;

    private Navigator() { }

    public static void init(StackPane appRoot) {
        root = appRoot;
    }

    /** Pindah ke layar lain, contoh: Navigator.goTo("dashboard-admin"). */
    public static <T> T goTo(String namaFxml) {
        FXMLLoader loader = loader(namaFxml);
        Parent halaman = load(loader);
        root.getChildren().setAll(halaman);
        halamanAktif = halaman;
        lapisanPopup = null;
        return loader.getController();
    }

    /** Menampilkan pop up dan mengembalikan controller-nya. */
    public static <T> T showPopup(String namaFxml) {
        closePopup();
        FXMLLoader loader = loader(namaFxml);
        Parent popup = load(loader);
        if (popup instanceof Region region) {
            region.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        }

        StackPane overlay = new StackPane(popup);
        overlay.getStyleClass().add("popup-overlay");
        halamanAktif.setEffect(new GaussianBlur(8));
        root.getChildren().add(overlay);
        lapisanPopup = overlay;
        return loader.getController();
    }

    public static void closePopup() {
        if (lapisanPopup != null) {
            root.getChildren().remove(lapisanPopup);
            lapisanPopup = null;
        }
        if (halamanAktif != null) {
            halamanAktif.setEffect(null);
        }
    }

    private static FXMLLoader loader(String namaFxml) {
        URL url = Navigator.class.getResource("/com/kelompok4/finalproject/view/" + namaFxml + ".fxml");
        if (url == null) {
            throw new IllegalArgumentException("FXML tidak ditemukan: " + namaFxml);
        }
        return new FXMLLoader(url);
    }

    private static Parent load(FXMLLoader loader) {
        try {
            return loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Gagal memuat " + loader.getLocation(), e);
        }
    }
}
