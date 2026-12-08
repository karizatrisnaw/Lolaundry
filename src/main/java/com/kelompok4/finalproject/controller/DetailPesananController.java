package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.exception.StatusTidakValidException;
import com.kelompok4.finalproject.model.StatusPesanan;
import com.kelompok4.finalproject.service.PesananService;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Pesan;
import com.kelompok4.finalproject.util.DropKategori;
import com.kelompok4.finalproject.util.Session;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;

/** Pop up detail pesanan. Petugas bisa mengubah status, admin hanya melihat. */
public class DetailPesananController {

    @FXML private Label idLabel;
    @FXML private Label tanggalLabel;
    @FXML private Label pelangganLabel;
    @FXML private Label hpLabel;
    @FXML private Label levelLabel;
    @FXML private Label statusLabel;
    @FXML private Label bayarLabel;
    @FXML private Label petugasLabel;
    @FXML private Label totalLabel;
    @FXML private Label diskonTitle;
    @FXML private Label diskonLabel;
    @FXML private Label totalBayarLabel;
    @FXML private Label catatanLabel;
    @FXML private ComboBox<StatusPesanan> statusCombo;
    @FXML private Button simpanButton;

    @FXML private TableView<DetailPesanan> itemTable;
    @FXML private TableColumn<DetailPesanan, String> noCol;
    @FXML private TableColumn<DetailPesanan, String> paketCol;
    @FXML private TableColumn<DetailPesanan, String> beratCol;
    @FXML private TableColumn<DetailPesanan, String> hargaCol;
    @FXML private TableColumn<DetailPesanan, String> subtotalCol;

    private Pesanan pesanan;
    private Runnable setelahSimpan = () -> { };
    private boolean modeBayarLangsung;

    public static void tampilkan(Pesanan pesanan) {
        tampilkan(pesanan, () -> { });
    }

    public static void tampilkan(Pesanan pesanan, Runnable setelahSimpan) {
        DetailPesananController c = Navigator.showPopup("detail-pesanan");
        c.pesanan = pesanan;
        c.setelahSimpan = setelahSimpan;
        c.isi();
    }

    /** Mode khusus dari Pesanan Baru (Bayar Sekarang): tombol "Lanjut" ke halaman Pembayaran. */
    public static void tampilkanBayarLangsung(Pesanan pesanan, Runnable aksiLanjut) {
        DetailPesananController c = Navigator.showPopup("detail-pesanan");
        c.pesanan = pesanan;
        c.modeBayarLangsung = true;
        c.setelahSimpan = aksiLanjut;
        c.statusCombo.setVisible(false);
        c.statusCombo.setManaged(false);
        c.simpanButton.setVisible(true);
        c.simpanButton.setManaged(true);
        c.simpanButton.setText("Lanjut");
        c.isi();
    }

    @FXML
    private void initialize() {
        TableHelper.teks(noCol, item -> String.valueOf(itemTable.getItems().indexOf(item) + 1));
        TableHelper.teks(paketCol, item -> item.getPaket().getNama());
        TableHelper.teks(beratCol, item -> Format.angka(item.getBerat()));
        TableHelper.teks(hargaCol, item -> Format.rupiah(item.getHargaDetail()));
        TableHelper.teks(subtotalCol, item -> Format.rupiah(item.getSubtotal()));
        TableHelper.lebarKolom(itemTable, 0.09, 0.30, 0.19, 0.19, 0.23);

        statusCombo.getItems().setAll(StatusPesanan.values());
        DropKategori.pasang(statusCombo);

        // admin hanya melihat, yang boleh mengubah status adalah petugas
        boolean bolehUbah = !Session.isAdmin();
        statusCombo.setVisible(bolehUbah);
        simpanButton.setVisible(bolehUbah);
        simpanButton.setManaged(bolehUbah);
    }

    private void isi() {
        idLabel.setText(pesanan.getId());
        tanggalLabel.setText(Format.tanggal(pesanan.getTanggal()));
        pelangganLabel.setText(pesanan.getPelanggan().getNama());
        hpLabel.setText(pesanan.getPelanggan().getNoHp());
        levelLabel.setText("Level " + pesanan.getPelanggan().getNomorLevel());
        statusLabel.setText(pesanan.getStatus().getLabel());
        bayarLabel.setText(pesanan.getStatusPembayaran());
        petugasLabel.setText(pesanan.getPetugas() == null ? "-" : pesanan.getPetugas().getNama());

        String catatan = pesanan.getCatatan();
        catatanLabel.setText(catatan == null || catatan.isBlank() ? "-" : catatan);
        diskonTitle.setText(pesanan.getDiskon() > 0
            ? "Diskon Level " + pesanan.getPelanggan().getNomorLevel() : "Diskon");

        itemTable.getItems().setAll(pesanan.getItems());

        totalLabel.setText(Format.rupiah(pesanan.getSubtotal()));
        diskonLabel.setText("- " + Format.rupiah(pesanan.getDiskon()));
        totalBayarLabel.setText(Format.rupiah(pesanan.getTotalBayar()));
        statusCombo.setValue(pesanan.getStatus());
    }

    @FXML
    private void handleSimpan() {
        if (modeBayarLangsung) {
            Navigator.closePopup();
            setelahSimpan.run();
            return;
        }
        if (statusCombo.getValue() != null) {
            try {
                // aturan maju satu tahap dicek di Pesanan.ubahStatus, lalu disimpan ke database
                new PesananService().ubahStatus(pesanan, statusCombo.getValue());
            } catch (StatusTidakValidException e) {
                ConfirmController.peringatanTengah("Status Tidak Valid", e.getMessage());
                statusCombo.setValue(pesanan.getStatus());
                return;
            } catch (SQLException e) {
                Pesan.errorSql("Gagal mengubah status", e);
                return;
            }
        }
        Navigator.closePopup();
        setelahSimpan.run();
    }

    @FXML
    private void handleKembali() {
        Navigator.closePopup();
    }
}
