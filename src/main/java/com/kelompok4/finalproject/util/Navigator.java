package com.kelompok4.finalproject.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;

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
    private static final Deque<Node> popupStack = new ArrayDeque<>();
    private static String namaHalamanAktif;
    private static String halamanSebelumnya;

    private Navigator() { }

    public static void init(StackPane appRoot) {
        root = appRoot;
    }

    public static String getNamaHalamanAktif() { return namaHalamanAktif; }
    public static String getHalamanSebelumnya() { return halamanSebelumnya; }

    /** Pindah ke layar lain, contoh: Navigator.goTo("dashboard-admin"). */
    public static <T> T goTo(String namaFxml) {
        halamanSebelumnya = namaHalamanAktif;
        namaHalamanAktif = namaFxml;
        FXMLLoader loader = loader(namaFxml);
        Parent halaman = load(loader);
        root.getChildren().setAll(halaman);
        halamanAktif = halaman;
        popupStack.clear();
        return loader.getController();
    }

    /** Menampilkan pop up utama (menggantikan pop up sebelumnya jika ada) dan mengembalikan controller-nya. */
    public static <T> T showPopup(String namaFxml) {
        closeAllPopups();
        return pushPopup(namaFxml);
    }

    /** Menumpuk pop up baru di atas pop up yang sedang terbuka (misal alert validasi di atas modal). */
    public static <T> T pushPopup(String namaFxml) {
        FXMLLoader loader = loader(namaFxml);
        Parent popup = load(loader);
        if (popup instanceof Region region) {
            region.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        }

        StackPane overlay = new StackPane(popup);
        overlay.getStyleClass().add("popup-overlay");
        if (halamanAktif != null && popupStack.isEmpty()) {
            halamanAktif.setEffect(new GaussianBlur(8));
        }
        root.getChildren().add(overlay);
        popupStack.push(overlay);
        return loader.getController();
    }

    public static void closePopup() {
        if (!popupStack.isEmpty()) {
            root.getChildren().remove(popupStack.pop());
        }
        if (popupStack.isEmpty() && halamanAktif != null) {
            halamanAktif.setEffect(null);
        }
    }

    private static void closeAllPopups() {
        while (!popupStack.isEmpty()) {
            root.getChildren().remove(popupStack.pop());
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
