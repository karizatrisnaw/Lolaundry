package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.util.Format;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Laporan pesanan & pendapatan dalam rentang tanggal. */
public class LaporanController {

    @FXML private SidebarController sidebarController;
    @FXML private DatePicker dariPicker;
    @FXML private DatePicker sampaiPicker;
    @FXML private Label jumlahLabel;
    @FXML private Label pendapatanLabel;
    @FXML private Label rataLabel;
    @FXML private Label rekapJudul;
    @FXML private GridPane rekapGrid;

    /** Hasil rekap: tanggal -> [jumlah pesanan, pendapatan]. */
    private final Map<LocalDate, double[]> rekap = new TreeMap<>();

    @FXML
    private void initialize() {
        Format.pasangFormatTanggal(dariPicker);
        Format.pasangFormatTanggal(sampaiPicker);
        sidebarController.setActive("laporan");
        dariPicker.setValue(LocalDate.now().minusDays(3));
        sampaiPicker.setValue(LocalDate.now());
        handleTampilkan();
    }

    @FXML
    private void handleTampilkan() {
        LocalDate dari = dariPicker.getValue();
        LocalDate sampai = sampaiPicker.getValue();
        if (dari == null || sampai == null) {
            return;
        }
        if (dari.isAfter(sampai)) {   // kalau terbalik, tukar
            LocalDate tmp = dari;
            dari = sampai;
            sampai = tmp;
        }

        List<Pesanan> pesanan = DataStore.getInstance().getPesananList();
        rekap.clear();
        int totalPesanan = 0;
        double totalPendapatan = 0;
        for (Pesanan p : pesanan) {
            if (p.getTanggal().isBefore(dari) || p.getTanggal().isAfter(sampai)) {
                continue;
            }
            double[] baris = rekap.computeIfAbsent(p.getTanggal(), t -> new double[2]);
            baris[0]++;
            totalPesanan++;
            if (p.isLunas()) {   // pendapatan hanya dari pesanan yang sudah dibayar
                baris[1] += p.getTotalBayar();
                totalPendapatan += p.getTotalBayar();
            }
        }

        jumlahLabel.setText(String.valueOf(totalPesanan));
        pendapatanLabel.setText(Format.rupiah(totalPendapatan));
        rataLabel.setText(Format.rupiah(totalPesanan == 0 ? 0 : totalPendapatan / totalPesanan));

        DateTimeFormatter strip = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        rekapJudul.setText("Rekap per Tanggal (" + dari.format(strip) + " s/d " + sampai.format(strip) + ")");
        isiTabel(totalPesanan, totalPendapatan);
    }

    private void isiTabel(int totalPesanan, double totalPendapatan) {
        rekapGrid.getChildren().clear();
        tambahBaris(0, "lap-head", "Tanggal", "Jumlah Pesanan", "Pendapatan");
        int baris = 1;
        for (Map.Entry<LocalDate, double[]> e : rekap.entrySet()) {
            tambahBaris(baris++, "lap-cell",
                Format.tanggal(e.getKey()),
                Format.angka(e.getValue()[0]),
                Format.rupiah(e.getValue()[1]));
        }
        Label[] total = tambahBaris(baris, "lap-cell", "Total", String.valueOf(totalPesanan), Format.rupiah(totalPendapatan));
        total[0].getStyleClass().setAll("label", "lap-total-label");
        for (Label l : total) {
            l.getStyleClass().add("lap-total");
        }
    }

    private Label[] tambahBaris(int baris, String gaya, String a, String b, String c) {
        Label[] sel = {new Label(a), new Label(b), new Label(c)};
        for (int kolom = 0; kolom < 3; kolom++) {
            Label l = sel[kolom];
            l.getStyleClass().addAll(gaya, "lap-row-line");
            l.setMaxWidth(Double.MAX_VALUE);
            rekapGrid.add(l, kolom, baris);
            GridPane.setHalignment(l, kolom == 1 ? HPos.CENTER : HPos.LEFT);
        }
        sel[1].setStyle("-fx-alignment: center;");
        return sel;
    }

    /** Menyimpan laporan ke file CSV (bisa dibuka di Excel). */
    @FXML
    private void handleEkspor() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan");
        chooser.setInitialFileName("laporan-lolaundry.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = chooser.showSaveDialog(rekapGrid.getScene().getWindow());
        if (file == null) {
            return;
        }
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            out.println("Tanggal;Jumlah Pesanan;Pendapatan");
            for (Map.Entry<LocalDate, double[]> e : rekap.entrySet()) {
                out.println(Format.tanggal(e.getKey()) + ";" + Format.angka(e.getValue()[0]) + ";" + Format.angka(e.getValue()[1]));
            }
        } catch (IOException ex) {
            rekapJudul.setText("Gagal menyimpan file: " + ex.getMessage());
        }
    }
}
