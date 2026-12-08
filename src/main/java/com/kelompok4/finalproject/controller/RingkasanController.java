package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.service.PesananService;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Pesan;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Pop up ringkasan setelah pesanan baru disimpan. */
public class RingkasanController {

    @FXML private Label namaLabel;
    @FXML private Label idHpLabel;
    @FXML private Label levelLabel;
    @FXML private Label tanggalLabel;
    @FXML private VBox itemBox;
    @FXML private Label subtotalLabel;
    @FXML private Label diskonTitle;
    @FXML private Label diskonLabel;
    @FXML private Label totalLabel;
    @FXML private Label metodeLabel;
    @FXML private Label catatanJudul;
    @FXML private Label catatanLabel;

    private Pesanan pesanan;
    private boolean bayarSekarang;
    private boolean sudahTersimpan;
    private Runnable setelahTutup;

    public static void tampilkan(Pesanan pesanan, boolean bayarSekarang, Runnable setelahTutup) {
        RingkasanController c = Navigator.showPopup("ringkasan");
        c.pesanan = pesanan;
        c.bayarSekarang = bayarSekarang;
        c.sudahTersimpan = false;
        c.setelahTutup = setelahTutup;
        c.isi(bayarSekarang);
    }

    private void isi(boolean bayarSekarang) {
        namaLabel.setText(pesanan.getPelanggan().getNama());
        idHpLabel.setText(pesanan.getId() + "  |  " + pesanan.getPelanggan().getNoHp());
        levelLabel.setText("Level " + pesanan.getPelanggan().getNomorLevel());
        tanggalLabel.setText(Format.tanggal(pesanan.getTanggal()));

        int no = 1;
        for (DetailPesanan item : pesanan.getDetailPesanan()) {
            GridPane baris = new GridPane();
            ColumnConstraints kiri = new ColumnConstraints();
            kiri.setHgrow(Priority.ALWAYS);
            baris.getColumnConstraints().addAll(kiri, new ColumnConstraints());

            Label nama = label(no++ + ". " + item.getPaket().getNama());
            Label rincian = label(Format.angka(item.getBerat()) + " kg x " + Format.rupiah(item.getHargaDetail()).replace("Rp ", ""));
            rincian.setStyle("-fx-padding: 0 0 0 26;");
            Label harga = label(Format.rupiah(item.getSubtotal()));
            baris.add(nama, 0, 0);
            baris.add(rincian, 0, 1);
            baris.add(harga, 1, 1);
            itemBox.getChildren().add(baris);
        }

        subtotalLabel.setText(Format.rupiah(pesanan.getSubtotal()));
        double persen = Pelanggan.persenDiskonDari(pesanan.getPelanggan());
        diskonTitle.setText("Diskon Level " + pesanan.getPelanggan().getNomorLevel() + (persen == 0 ? "" : " (" + (int) persen + "%)"));
        diskonLabel.setText("-" + Format.rupiah(pesanan.getDiskon()));
        totalLabel.setText(Format.rupiah(pesanan.getTotalBayar()));
        String catatan = pesanan.getCatatan();
        boolean adaCatatan = catatan != null && !catatan.isBlank() && !"-".equals(catatan.trim());
        catatanJudul.setVisible(adaCatatan);
        catatanJudul.setManaged(adaCatatan);
        catatanLabel.setVisible(adaCatatan);
        catatanLabel.setManaged(adaCatatan);
        if (adaCatatan) {
            catatanLabel.setText(catatan);
        }

        metodeLabel.setText(bayarSekarang ? "Bayar Sekarang (lanjut ke Pembayaran)" : "Bayar Nanti");
    }

    private Label label(String teks) {
        Label l = new Label(teks);
        l.getStyleClass().add("r-text");
        return l;
    }

    @FXML
    private void handleKembali() {
        // Hanya tutup pop-up tanpa menyimpan ke database, supaya form Pesanan Baru tetap utuh
        Navigator.closePopup();
    }

    @FXML
    private void handleCetak() {
        if (!sudahTersimpan) {
            try {
                new PesananService().simpanPesanan(pesanan);
                sudahTersimpan = true;
            } catch (SQLException e) {
                Pesan.errorSql("Gagal menyimpan pesanan", e);
                return;
            }
        }
        if (bayarSekarang) {
            Navigator.closePopup();
            if (setelahTutup != null) {
                setelahTutup.run();
            }
        } else {
            PesananBaruController.hapusDraft();
            StrukController.tampilkan(pesanan, setelahTutup);
        }
    }
}
