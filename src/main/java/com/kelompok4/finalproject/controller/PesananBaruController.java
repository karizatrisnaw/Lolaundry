package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Session;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;

import java.time.LocalDate;

public class PesananBaruController {

    private static final int MAKS_CATATAN = 100;

    @FXML private SidebarController sidebarController;

    // 1. Data pelanggan
    @FXML private javafx.scene.control.TextField cariPelangganField;
    @FXML private Label pelangganError;
    @FXML private Label idPelangganLabel;
    @FXML private Label namaPelangganLabel;
    @FXML private Label hpPelangganLabel;
    @FXML private Label levelPelangganLabel;

    // 2. Buat pesanan
    @FXML private ComboBox<Paket> paketCombo;
    @FXML private Spinner<Integer> beratSpinner;
    @FXML private DatePicker tanggalPicker;
    @FXML private Label itemError;
    @FXML private TableView<DetailPesanan> itemTable;
    @FXML private TableColumn<DetailPesanan, String> noCol;
    @FXML private TableColumn<DetailPesanan, String> paketCol;
    @FXML private TableColumn<DetailPesanan, String> hargaCol;
    @FXML private TableColumn<DetailPesanan, String> beratCol;
    @FXML private TableColumn<DetailPesanan, String> totalCol;
    @FXML private TableColumn<DetailPesanan, String> aksiCol;
    @FXML private TextArea catatanArea;
    @FXML private Label catatanCounter;
    @FXML private Label subtotalLabel;
    @FXML private Label diskonTitle;
    @FXML private Label diskonLabel;
    @FXML private Label totalLabel;
    @FXML private ToggleButton bayarSekarangButton;
    @FXML private ToggleButton bayarNantiButton;

    private final DataStore data = DataStore.getInstance();
    private Pelanggan pelanggan;

    @FXML
    private void initialize() {
        Format.pasangFormatTanggal(tanggalPicker);
        sidebarController.setActive("pesanan-baru");

        paketCombo.getItems().setAll(data.getPaketList());
        beratSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1, 1));
        tanggalPicker.setValue(LocalDate.now());

        TableHelper.teks(noCol, item -> String.valueOf(itemTable.getItems().indexOf(item) + 1));
        TableHelper.teks(paketCol, item -> item.getPaket().getNama());
        TableHelper.teks(hargaCol, item -> Format.rupiah(item.getHargaDetail()));
        TableHelper.teks(beratCol, item -> Format.angka(item.getBerat()));
        TableHelper.teks(totalCol, item -> Format.rupiah(item.getSubtotal()));
        TableHelper.aksiHapusUbah(aksiCol, "trash-gray", "edit-gray", this::hapusItem, this::ubahItem);
        TableHelper.lebarKolom(itemTable, 0.06, 0.19, 0.20, 0.20, 0.21, 0.14);

        // catatan maksimal 100 karakter + penghitung
        catatanArea.setTextFormatter(new TextFormatter<String>(c ->
            c.getControlNewText().length() <= MAKS_CATATAN ? c : null));
        catatanArea.textProperty().addListener((o, lama, baru) ->
            catatanCounter.setText(baru.length() + "/" + MAKS_CATATAN));

        // ikon radio di tombol pilihan pembayaran
        bayarSekarangButton.selectedProperty().addListener((o, a, b) -> perbaruiRadio());
        bayarNantiButton.selectedProperty().addListener((o, a, b) -> perbaruiRadio());
        perbaruiRadio();

        tampilkanPelanggan();
        hitungTotal();
    }

    // ------------------------------------------------------------ pelanggan

    @FXML
    private void handleCariPelanggan() {
        String kunci = cariPelangganField.getText();
        pelanggan = kunci.isBlank() ? null : data.cariPelanggan(kunci);
        tampilkanError(pelangganError, pelanggan == null ? "Pelanggan tidak ditemukan." : null);
        tampilkanPelanggan();
        hitungTotal();
    }

    @FXML
    private void handleResetPelanggan() {
        cariPelangganField.clear();
        pelanggan = null;
        tampilkanError(pelangganError, null);
        tampilkanPelanggan();
        hitungTotal();
    }

    private void tampilkanPelanggan() {
        idPelangganLabel.setText(pelanggan == null ? "-" : pelanggan.getId());
        namaPelangganLabel.setText(pelanggan == null ? "-" : pelanggan.getNama());
        hpPelangganLabel.setText(pelanggan == null ? "-" : pelanggan.getNoHp());
        levelPelangganLabel.setText(pelanggan == null ? "-" : "lvl " + pelanggan.getNomorLevel());
    }

    // ------------------------------------------------------------ item pesanan

    @FXML
    private void handleTambahItem() {
        Paket paket = paketCombo.getValue();
        Integer berat = beratSpinner.getValue();
        if (paket == null || berat == null || berat <= 0) {
            tampilkanError(itemError, "Pilih paket dan isi berat terlebih dahulu.");
            return;
        }
        tampilkanError(itemError, null);
        itemTable.getItems().add(new DetailPesanan(data.idDetailBaru(), null, paket, berat));
        paketCombo.setValue(null);
        hitungTotal();
    }

    private void hapusItem(DetailPesanan item) {
        itemTable.getItems().remove(item);
        itemTable.refresh();
        hitungTotal();
    }

    /** Mengubah item: datanya dikembalikan ke form lalu dihapus dari tabel. */
    private void ubahItem(DetailPesanan item) {
        paketCombo.setValue(item.getPaket());
        beratSpinner.getValueFactory().setValue(item.getBerat());
        hapusItem(item);
    }

    private void hitungTotal() {
        long subtotal = itemTable.getItems().stream().mapToLong(DetailPesanan::getSubtotal).sum();
        int persen = (pelanggan != null && pelanggan.getLevel() != null)
            ? pelanggan.getLevel().getDiscount() : 0;
        long potongan = subtotal * persen / 100;

        subtotalLabel.setText(Format.rupiah(subtotal));
        diskonTitle.setText(persen == 0 ? "Diskon" : "Diskon Level " + pelanggan.getNomorLevel() + " (" + persen + "%)");
        diskonLabel.setText("-" + Format.rupiah(potongan));
        totalLabel.setText(Format.rupiah(subtotal - potongan));
    }

    private void perbaruiRadio() {
        bayarSekarangButton.setGraphic(radio(bayarSekarangButton.isSelected()));
        bayarNantiButton.setGraphic(radio(bayarNantiButton.isSelected()));
        // salah satu harus selalu terpilih
        if (!bayarSekarangButton.isSelected() && !bayarNantiButton.isSelected()) {
            bayarNantiButton.setSelected(true);
        }
    }

    private ImageView radio(boolean terpilih) {
        ImageView img = new ImageView(TableHelper.gambar(terpilih ? "radio-on" : "radio-off"));
        img.setFitWidth(40);
        img.setFitHeight(40);
        return img;
    }

    // ------------------------------------------------------------ simpan

    @FXML
    private void handleSimpan() {
        if (pelanggan == null) {
            tampilkanError(pelangganError, "Cari dan pilih pelanggan terlebih dahulu.");
            return;
        }
        if (itemTable.getItems().isEmpty()) {
            tampilkanError(itemError, "Tambahkan minimal satu paket.");
            return;
        }

        LocalDate tanggal = tanggalPicker.getValue() == null ? LocalDate.now() : tanggalPicker.getValue();
        Pesanan pesanan = new Pesanan(data.idPesananBaru(), pelanggan, Session.getPengguna(), tanggal);
        for (DetailPesanan item : itemTable.getItems()) {
            item.setIdPesanan(pesanan.getIdPesanan());
            pesanan.tambahDetail(item);
            data.getDetailPesananList().add(item);
        }
        pesanan.setCatatan(catatanArea.getText());
        pesanan.hitungUlang();
        data.getPesananList().add(0, pesanan);

        boolean bayarSekarang = bayarSekarangButton.isSelected();
        RingkasanController.tampilkan(pesanan, bayarSekarang, () -> {
            if (bayarSekarang) {
                PembayaranController.bukaDenganPesanan(pesanan.getId());
            } else {
                Navigator.goTo("pesanan-baru");   // form kosong lagi
            }
        });
    }

    private void tampilkanError(Label label, String pesan) {
        label.setText(pesan == null ? "" : pesan);
        label.setVisible(pesan != null);
        label.setManaged(pesan != null);
    }
}
