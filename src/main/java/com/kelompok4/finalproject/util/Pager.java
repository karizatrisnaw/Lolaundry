package com.kelompok4.finalproject.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.util.List;

/**
 * Pagination sederhana seperti di desain: [1] [2] [3]  Next >
 */
public class Pager<T> {
    private final TableView<T> tabel;
    private final HBox wadah;
    private final int perHalaman;
    private List<T> semuaData = List.of();
    private int halaman = 0;

    public Pager(TableView<T> tabel, HBox wadah, int perHalaman) {
        this.tabel = tabel;
        this.wadah = wadah;
        this.perHalaman = perHalaman;
        wadah.setSpacing(8);
    }

    public void setData(List<T> data) {
        this.semuaData = data;
        int maks = Math.max(0, jumlahHalaman() - 1);
        halaman = Math.min(halaman, maks);
        tampilkan();
    }

    private int jumlahHalaman() {
        return Math.max(1, (int) Math.ceil(semuaData.size() / (double) perHalaman));
    }

    private void tampilkan() {
        int dari = halaman * perHalaman;
        int sampai = Math.min(dari + perHalaman, semuaData.size());
        ObservableList<T> isi = FXCollections.observableArrayList(semuaData.subList(dari, sampai));
        tabel.setItems(isi);
        buatTombol();
    }

    private void buatTombol() {
        wadah.getChildren().clear();
        int totalHalaman = jumlahHalaman();
        boolean perluPager = totalHalaman > 1;
        wadah.setVisible(perluPager);
        wadah.setManaged(perluPager);
        if (!perluPager) {
            return;
        }
        for (int i = 0; i < totalHalaman; i++) {
            int nomor = i;
            Button b = new Button(String.valueOf(i + 1));
            b.getStyleClass().add("page-btn");
            if (i == halaman) {
                b.getStyleClass().add("current");
            }
            b.setOnAction(e -> { halaman = nomor; tampilkan(); });
            wadah.getChildren().add(b);
        }
        Button next = new Button("Next");
        next.getStyleClass().add("page-next");
        ImageView panah = new ImageView(TableHelper.gambar("chevron-right"));
        panah.setFitWidth(7);
        panah.setFitHeight(12);
        next.setGraphic(panah);
        next.setDisable(halaman >= totalHalaman - 1);
        next.setOnAction(e -> { halaman++; tampilkan(); });
        wadah.getChildren().add(next);
    }
}
