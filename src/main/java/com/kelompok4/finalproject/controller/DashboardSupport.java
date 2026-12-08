package com.kelompok4.finalproject.controller;

import javafx.scene.Node;
import javafx.scene.layout.Region;

/**
 * Bantuan toggle buka-tutup sidebar lewat tombol menu (☰) di TopBar.
 * Memakai BorderPane sehingga saat sidebar dibuka, konten bergeser rapi tanpa tertutup.
 */
final class DashboardSupport {
    private DashboardSupport() { }

    static void pasangToggleSidebar(Node sidebar, TopBarController topBar) {
        if (sidebar instanceof Region region) {
            region.setMaxHeight(Double.MAX_VALUE);
        }
        tampilkan(sidebar, false);
        if (topBar != null) {
            topBar.setOnMenu(() -> tampilkan(sidebar, !sidebar.isVisible()));
        }
    }

    /** Pasang toggle buka-tutup sidebar untuk halaman BorderPane (sidebar awalnya tampil). */
    static void pasangToggle(Node sidebar, TopBarController topBar) {
        if (sidebar != null && topBar != null) {
            topBar.setOnMenu(() -> tampilkan(sidebar, !sidebar.isVisible()));
        }
    }

    private static void tampilkan(Node sidebar, boolean tampil) {
        sidebar.setVisible(tampil);
        sidebar.setManaged(tampil);
    }
}
