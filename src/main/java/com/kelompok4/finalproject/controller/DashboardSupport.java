package com.kelompok4.finalproject.controller;

import javafx.scene.Node;
import javafx.scene.layout.Region;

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
