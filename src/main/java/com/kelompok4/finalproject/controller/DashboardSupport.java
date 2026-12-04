package com.kelompok4.finalproject.controller;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Bantuan kecil untuk dashboard: sidebar disembunyikan dan bisa dibuka lewat tombol ☰.
 * Sidebar ditampilkan menimpa (overlay) konten, supaya kartu tidak menyempit
 * dan teksnya tidak terpotong — sesuai desain Figma yang full-width.
 */
final class DashboardSupport {
    private DashboardSupport() { }

    static void pasangToggleSidebar(Node sidebar, TopBarController topBar) {
        if (sidebar instanceof Region region) {
            region.setMaxHeight(Double.MAX_VALUE);
        }
        StackPane.setAlignment(sidebar, Pos.CENTER_LEFT);
        tampilkan(sidebar, false);
        topBar.setOnMenu(() -> tampilkan(sidebar, !sidebar.isVisible()));
    }

    private static void tampilkan(Node sidebar, boolean tampil) {
        sidebar.setVisible(tampil);
        sidebar.setManaged(tampil);
    }
}
