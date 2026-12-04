package com.kelompok4.finalproject.util;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Fungsi bantu supaya kode TableView di controller lebih pendek.
 */
public final class TableHelper {

    private TableHelper() { }

    /** Mengisi kolom dengan teks dari objek, contoh: teks(kolomNama, p -> p.getNama()). */
    public static <T> void teks(TableColumn<T, String> kolom, Function<T, String> ambilTeks) {
        kolom.setCellValueFactory(data -> new SimpleStringProperty(ambilTeks.apply(data.getValue())));
    }

    /** Kolom berisi satu tombol kecil, contoh "Lihat Detail". */
    public static <T> void tombol(TableColumn<T, String> kolom, String teks, Consumer<T> aksi) {
        kolom.setCellFactory(c -> new TableCell<>() {
            private final Button tombol = new Button(teks);
            {
                tombol.getStyleClass().addAll("btn-primary", "small");
                tombol.setOnAction(e -> aksi.accept(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : tombol);
                setAlignment(Pos.CENTER);
            }
        });
    }

    /** Kolom "Aksi" berisi ikon hapus (tempat sampah) dan ubah (pensil). */
    public static <T> void aksiHapusUbah(TableColumn<T, String> kolom, String ikonHapus, String ikonUbah,
                                         Consumer<T> hapus, Consumer<T> ubah) {
        kolom.setCellFactory(c -> new TableCell<>() {
            private final HBox kotak = new HBox(8,
                ikonTombol(ikonHapus, () -> hapus.accept(getTableView().getItems().get(getIndex()))),
                ikonTombol(ikonUbah, () -> ubah.accept(getTableView().getItems().get(getIndex()))));
            {
                kotak.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : kotak);
            }
        });
    }

    /** Kolom berisi label berwarna (badge), warnanya ditentukan oleh fungsi kelasCss. */
    public static <T> void badge(TableColumn<T, String> kolom, Function<T, String> kelasCss) {
        kolom.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(item);
                badge.getStyleClass().addAll("badge", kelasCss.apply(getTableView().getItems().get(getIndex())));
                setGraphic(badge);
                setAlignment(Pos.CENTER);
            }
        });
    }

    public static Button ikonTombol(String namaIkon, Runnable aksi) {
        ImageView ikon = new ImageView(gambar(namaIkon));
        ikon.setFitWidth(23);
        ikon.setFitHeight(23);
        ikon.setPreserveRatio(true);
        Button tombol = new Button();
        tombol.setGraphic(ikon);
        tombol.getStyleClass().add("icon-button");
        tombol.setOnAction(e -> aksi.run());
        return tombol;
    }

    public static Image gambar(String nama) {
        return new Image(TableHelper.class.getResourceAsStream("/com/kelompok4/finalproject/images/" + nama + ".png"));
    }

    /** Membagi lebar kolom sesuai persen (total 1.0) supaya mirip Figma. */
    @SafeVarargs
    public static <T> void lebarKolom(TableView<T> tabel, double... persen) {
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        for (int i = 0; i < persen.length && i < tabel.getColumns().size(); i++) {
            tabel.getColumns().get(i).prefWidthProperty().bind(tabel.widthProperty().subtract(4).multiply(persen[i]));
            tabel.getColumns().get(i).setReorderable(false);
            tabel.getColumns().get(i).setSortable(false);
            tabel.getColumns().get(i).setResizable(false);
        }
    }
}
