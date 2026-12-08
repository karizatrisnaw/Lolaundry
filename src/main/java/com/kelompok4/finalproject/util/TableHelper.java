package com.kelompok4.finalproject.util;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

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

    /** Mengisi kolom dengan teks yang bisa turun baris (wrap) jika terlalu panjang. */
    public static <T> void teksWrap(TableColumn<T, String> kolom, Function<T, String> ambilTeks) {
        kolom.setCellValueFactory(data -> new SimpleStringProperty(ambilTeks.apply(data.getValue())));
        kolom.setCellFactory(c -> new TableCell<>() {
            private final Label label = new Label();
            {
                label.setWrapText(true);
                label.setAlignment(Pos.CENTER);
                label.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
                label.maxWidthProperty().bind(kolom.widthProperty().subtract(14));
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    label.setText(item);
                    label.setStyle("-fx-font-family: inherit; -fx-font-weight: inherit; -fx-font-size: inherit; -fx-text-fill: inherit;");
                    setGraphic(label);
                }
            }
        });
    }

    /** Kolom berisi satu tombol kecil, contoh "Lihat Detail". */
    public static <T> void tombol(TableColumn<T, String> kolom, String teks, Consumer<T> aksi) {
        kolom.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
            data.getValue() == null ? null : String.valueOf(System.identityHashCode(data.getValue()))));
        kolom.setCellFactory(c -> new TableCell<>() {
            private final Button tombol = new Button(teks);
            {
                tombol.getStyleClass().addAll("btn-primary", "small");
                tombol.setMinWidth(Region.USE_PREF_SIZE);
                tombol.setOnAction(e -> {
                    int idx = getIndex();
                    if (getTableView() != null && idx >= 0 && idx < getTableView().getItems().size()) {
                        aksi.accept(getTableView().getItems().get(idx));
                    }
                });
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                boolean adaData = !empty && getTableView() != null
                    && getIndex() >= 0 && getIndex() < getTableView().getItems().size();
                setText(null);
                setGraphic(adaData ? tombol : null);
            }
        });
    }

    /** Kolom "Aksi" berisi ikon hapus (tempat sampah) dan ubah (pensil). */
    public static <T> void aksiHapusUbah(TableColumn<T, String> kolom, String ikonHapus, String ikonUbah,
                                         Consumer<T> hapus, Consumer<T> ubah) {
        kolom.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
            data.getValue() == null ? null : String.valueOf(System.identityHashCode(data.getValue()))));
        kolom.setCellFactory(c -> new TableCell<>() {
            private final HBox kotak = new HBox(8,
                ikonTombol(ikonHapus, () -> {
                    int idx = getIndex();
                    if (getTableView() != null && idx >= 0 && idx < getTableView().getItems().size()) {
                        hapus.accept(getTableView().getItems().get(idx));
                    }
                }),
                ikonTombol(ikonUbah, () -> {
                    int idx = getIndex();
                    if (getTableView() != null && idx >= 0 && idx < getTableView().getItems().size()) {
                        ubah.accept(getTableView().getItems().get(idx));
                    }
                }));
            {
                kotak.setAlignment(Pos.CENTER);
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                boolean adaData = !empty && getTableView() != null
                    && getIndex() >= 0 && getIndex() < getTableView().getItems().size();
                setText(null);
                setGraphic(adaData ? kotak : null);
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
