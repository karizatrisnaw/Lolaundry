package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.MetodePembayaran;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.DropKategori;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class PembayaranController {

    @FXML private SidebarController sidebarController;
    @FXML private TextField cariField;
    @FXML private Label pesanLabel;
    @FXML private TextField idField;
    @FXML private TextField namaField;
    @FXML private TextField levelField;
    @FXML private TextField tanggalField;
    @FXML private TextField hpField;
    @FXML private TextField totalField;
    @FXML private TextField diskonField;
    @FXML private TextField totalBayarField;
    @FXML private ComboBox<MetodePembayaran> metodeCombo;
    @FXML private TextField uangField;
    @FXML private TextField kembalianField;
    @FXML private Button bayarButton;

    @FXML private TableView<DetailPesanan> itemTable;
    @FXML private TableColumn<DetailPesanan, String> noCol;
    @FXML private TableColumn<DetailPesanan, String> paketCol;
    @FXML private TableColumn<DetailPesanan, String> beratCol;
    @FXML private TableColumn<DetailPesanan, String> hargaCol;
    @FXML private TableColumn<DetailPesanan, String> subtotalCol;

    private Pesanan pesanan;

    /** Dipakai dari layar Pesanan Baru: buka pembayaran dan langsung isi id pesanan. */
    public static void bukaDenganPesanan(String idPesanan) {
        PembayaranController c = Navigator.goTo("pembayaran");
        c.cariField.setText(idPesanan);
        c.handleCari();
    }

    @FXML
    private void initialize() {
        sidebarController.setActive("pembayaran");

        metodeCombo.getItems().setAll(MetodePembayaran.values());
        DropKategori.pasang(metodeCombo);
        metodeCombo.setValue(MetodePembayaran.TUNAI);
        metodeCombo.valueProperty().addListener((o, a, b) -> hitungKembalian());

        TableHelper.teks(noCol, item -> String.valueOf(itemTable.getItems().indexOf(item) + 1));
        TableHelper.teks(paketCol, item -> item.getPaket().getNama());
        TableHelper.teks(beratCol, item -> Format.angka(item.getBerat()));
        TableHelper.teks(hargaCol, item -> Format.rupiah(item.getHargaDetail()));
        TableHelper.teks(subtotalCol, item -> Format.rupiah(item.getSubtotal()));
        TableHelper.lebarKolom(itemTable, 0.09, 0.30, 0.18, 0.18, 0.25);

        uangField.textProperty().addListener((o, a, b) -> hitungKembalian());
    }

    @FXML
    private void handleCari() {
        Pesanan ditemukan = DataStore.getInstance().cariPesanan(cariField.getText());
        if (ditemukan == null) {
            kosongkan();
            tampilkanPesan("Pesanan dengan id \"" + cariField.getText().trim() + "\" tidak ditemukan.", true);
            return;
        }
        pesanan = ditemukan;
        idField.setText(pesanan.getId());
        namaField.setText(pesanan.getPelanggan().getNama());
        levelField.setText("Level " + pesanan.getPelanggan().getNomorLevel());
        tanggalField.setText(Format.tanggal(pesanan.getTanggal()));
        hpField.setText(pesanan.getPelanggan().getNoHp());
        itemTable.getItems().setAll(pesanan.getItems());
        totalField.setText(Format.rupiah(pesanan.getSubtotal()));
        diskonField.setText(Format.rupiah(pesanan.getDiskon()));
        totalBayarField.setText(Format.rupiah(pesanan.getTotalBayar()));
        uangField.clear();
        hitungKembalian();

        bayarButton.setDisable(pesanan.isLunas());
        if (pesanan.isLunas()) {
            tampilkanPesan("Pesanan ini sudah lunas.", false);
        } else {
            tampilkanPesan(null, false);
        }
    }

    private void hitungKembalian() {
        if (pesanan == null) {
            kembalianField.clear();
            return;
        }
        if (metodeCombo.getValue() == MetodePembayaran.TRANSFER) {
            // transfer selalu pas, jadi uang diterima = total bayar
            uangField.setText(Format.angka(pesanan.getTotalBayar()));
        }
        double uang = Format.parseAngka(uangField.getText());
        double kembali = uang - pesanan.getTotalBayar();
        kembalianField.setText(uang == 0 ? "" : Format.rupiah(Math.max(0, kembali)));
    }

    @FXML
    private void handleBayar() {
        if (pesanan == null) {
            tampilkanPesan("Cari pesanan terlebih dahulu.", true);
            return;
        }
        double uang = Format.parseAngka(uangField.getText());
        if (uang < pesanan.getTotalBayar()) {
            tampilkanPesan("Uang diterima kurang dari total bayar.", true);
            return;
        }
        pesanan.setLunas(true);
        pesanan.setMetode(metodeCombo.getValue());
        pesanan.getPelanggan().tambahTransaksi(pesanan.getTotalBayar());
        bayarButton.setDisable(true);
        tampilkanPesan("Pembayaran berhasil. Kembalian " + kembalianField.getText(), false);
        StrukController.tampilkan(pesanan, () -> { });
    }

    @FXML
    private void handleBatal() {
        cariField.clear();
        kosongkan();
        tampilkanPesan(null, false);
    }

    private void kosongkan() {
        pesanan = null;
        for (TextField f : new TextField[]{idField, namaField, levelField, tanggalField, hpField,
                totalField, diskonField, totalBayarField, uangField, kembalianField}) {
            f.clear();
        }
        itemTable.getItems().clear();
        bayarButton.setDisable(false);
    }

    private void tampilkanPesan(String pesan, boolean error) {
        pesanLabel.setText(pesan == null ? "" : pesan);
        pesanLabel.setVisible(pesan != null);
        pesanLabel.setManaged(pesan != null);
        pesanLabel.getStyleClass().remove("error");
        if (error) {
            pesanLabel.getStyleClass().add("error");
        }
    }
}
