package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Pop up struk yang bisa dicetak ke printer. */
public class StrukController {

    @FXML private VBox kertas;
    @FXML private Label idLabel;
    @FXML private Label tanggalLabel;
    @FXML private GridPane infoGrid;
    @FXML private Label infoLabel;

    private Runnable setelahTutup = () -> { };

    public static void tampilkan(Pesanan pesanan, Runnable setelahTutup) {
        StrukController c = Navigator.showPopup("struk");
        c.setelahTutup = setelahTutup;
        c.isi(pesanan);
    }

    private void isi(Pesanan p) {
        idLabel.setText(p.getId());
        tanggalLabel.setText(p.getTanggal().format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"))));

        StringBuilder paket = new StringBuilder();
        for (DetailPesanan item : p.getDetailPesanan()) {
            if (paket.length() > 0) {
                paket.append("\n");
            }
            paket.append(item.getPaket().getNama()).append(" (").append(Format.angka(item.getBerat())).append(" kg)");
        }

        int baris = 0;
        baris = tambah(baris, "Nama Petugas", p.getUser() == null ? "-" : p.getUser().getNama());
        baris = tambah(baris, "Nama", p.getPelanggan().getNama());
        baris = tambah(baris, "No. Hp", p.getPelanggan().getNoHp());
        baris = tambah(baris, "Paket", paket.toString());
        baris = tambah(baris, "Estimasi", p.getEstimasiTeks());
        baris = tambah(baris, "Harga", Format.rupiah(p.getTotalBayar()));
        if (p.getCatatan() != null && !p.getCatatan().isBlank() && !"-".equals(p.getCatatan().trim())) {
            baris = tambah(baris, "Catatan", p.getCatatan());
        }
        tambah(baris, "Status", p.getStatusPembayaran());
    }

    private int tambah(int baris, String judul, String isi) {
        Label kiri = new Label(judul);
        Label kanan = new Label(": " + isi);
        kiri.getStyleClass().add("s-text");
        kanan.getStyleClass().add("s-text");
        infoGrid.add(kiri, 0, baris);
        infoGrid.add(kanan, 1, baris);
        return baris + 1;
    }

    @FXML
    private void handleCetak() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            infoLabel.setText("Struk berhasil dicetak.");
            ConfirmController.infoTengah("Cetak Struk", "Struk berhasil dicetak.");
            return;
        }
        if (job.showPrintDialog(kertas.getScene().getWindow()) && job.printPage(kertas)) {
            job.endJob();
            infoLabel.setText("Struk berhasil dicetak.");
            ConfirmController.infoTengah("Cetak Struk", "Struk berhasil dicetak.");
        }
    }

    @FXML
    private void handleKembali() {
        Navigator.closePopup();
        setelahTutup.run();
    }
}
