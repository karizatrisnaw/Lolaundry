package com.kelompok4.finalproject.util;

import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.skin.ComboBoxListViewSkin;

/**
 * Gaya bersama untuk dropdown "Drop Down Pembayaran" dan "Drop Down Status" di Figma.
 * Class CSS: drop-kategori (kontrol) dan drop-kategori-popup (ListView di jendela popup).
 */
public final class DropKategori {

    private DropKategori() {}

    public static <T> void pasang(ComboBox<T> combo) {
        if (!combo.getStyleClass().contains("drop-kategori")) {
            combo.getStyleClass().add("drop-kategori");
        }

        combo.setCellFactory(list -> cellTeks());
        combo.setButtonCell(cellTeks());

        Runnable pasangPopup = () -> {
            if (!(combo.getSkin() instanceof ComboBoxListViewSkin<?> skin)) {
                return;
            }
            if (skin.getPopupContent() instanceof ListView<?> list) {
                if (!list.getStyleClass().contains("drop-kategori-popup")) {
                    list.getStyleClass().add("drop-kategori-popup");
                }
                int n = Math.max(combo.getItems().size(), 2);
                combo.setVisibleRowCount(n);
                list.setFixedCellSize(55);
                list.setPrefHeight(7 + n * 55);
                list.setMinWidth(combo.getWidth());
                list.setPrefWidth(combo.getWidth());
            }
        };

        if (combo.getSkin() != null) {
            pasangPopup.run();
        }
        combo.skinProperty().addListener((o, a, b) -> pasangPopup.run());
        combo.showingProperty().addListener((o, a, showing) -> {
            if (Boolean.TRUE.equals(showing)) {
                pasangPopup.run();
            }
        });
        combo.getItems().addListener((javafx.collections.ListChangeListener<? super T>) c -> pasangPopup.run());
    }

    private static <T> ListCell<T> cellTeks() {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        };
    }
}
