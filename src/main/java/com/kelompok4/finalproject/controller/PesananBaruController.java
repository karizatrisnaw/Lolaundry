package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.dao.PaketDAO;
import com.kelompok4.finalproject.dao.PelangganDAO;
import com.kelompok4.finalproject.service.PesananService;
import com.kelompok4.finalproject.exception.BeratTidakValidException;
import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Pesan;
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
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.sql.SQLException;

public class PesananBaruController {

    private static final int MAKS_CATATAN = 100;

    @FXML private VBox sidebar;
    @FXML private SidebarController sidebarController;
    @FXML private TopBarController topBarController;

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

    private final PesananService pesananService = new PesananService();
    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private Pelanggan pelanggan;

    private record DraftPesanan(String cariPelanggan, Pelanggan pelanggan, Paket paket, int berat,
                                LocalDate tanggal, List<DetailPesanan> items, String catatan, boolean bayarSekarang) { }
    private static DraftPesanan draft;

    public static void hapusDraft() {
        draft = null;
    }

    @FXML
    private void initialize() {
        Format.pasangFormatTanggal(tanggalPicker);
        sidebarController.setActive("pesanan-baru");
        topBarController.setJudulFitur("Pesanan Baru");
        DashboardSupport.pasangToggle(sidebar, topBarController);

        try {
            paketCombo.getItems().setAll(new PaketDAO().getAll());
        } catch (SQLException e) {
            Pesan.errorSql("Gagal memuat paket", e);
        }
        beratSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100, 0, 1));
        tanggalPicker.setValue(LocalDate.now());
        pasangValidasiTanggal();

        TableHelper.teks(noCol, item -> String.valueOf(itemTable.getItems().indexOf(item) + 1));
        TableHelper.teksWrap(paketCol, item -> item.getPaket().getNama());
        TableHelper.teks(hargaCol, item -> Format.rupiah(item.getHargaDetail()));
        TableHelper.teks(beratCol, item -> Format.angka(item.getBerat()));
        TableHelper.teks(totalCol, item -> Format.rupiah(item.getSubtotal()));
        TableHelper.aksiHapusUbah(aksiCol, "trash-gray", "edit-gray", this::hapusItem, this::ubahItem);
        TableHelper.lebarKolom(itemTable, 0.06, 0.28, 0.18, 0.14, 0.20, 0.14);

        // catatan maksimal 100 karakter + penghitung
        catatanArea.setTextFormatter(new TextFormatter<String>(c ->
            c.getControlNewText().length() <= MAKS_CATATAN ? c : null));
        catatanArea.textProperty().addListener((o, lama, baru) ->
            catatanCounter.setText(baru.length() + "/" + MAKS_CATATAN));

        // ikon radio di tombol pilihan pembayaran
        bayarSekarangButton.selectedProperty().addListener((o, a, b) -> perbaruiRadio());
        bayarNantiButton.selectedProperty().addListener((o, a, b) -> perbaruiRadio());
        perbaruiRadio();

        if ("pembayaran".equals(Navigator.getHalamanSebelumnya()) && draft != null) {
            pulihkanDraft();
        } else {
            draft = null;
            tampilkanPelanggan();
            hitungTotal();
        }
    }

    private void pasangValidasiTanggal() {
        tanggalPicker.setDayCellFactory(picker -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (item != null && item.isAfter(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #ececec; -fx-text-fill: #b0b0b0;");
                }
            }
        });
        tanggalPicker.valueProperty().addListener((obs, lama, baru) -> {
            if (baru != null && baru.isAfter(LocalDate.now())) {
                LocalDate batas = LocalDate.now();
                javafx.application.Platform.runLater(() -> {
                    tanggalPicker.setValue(lama != null && !lama.isAfter(batas) ? lama : batas);
                    ConfirmController.peringatanTengah(
                        "Tanggal Tidak Valid",
                        "Tanggal pemesanan tidak boleh melebihi hari ini (" + Format.tanggal(batas) + ")."
                    );
                });
            }
        });
        tanggalPicker.getEditor().focusedProperty().addListener((obs, duluFokus, fokus) -> {
            if (!fokus) {
                String teks = tanggalPicker.getEditor().getText();
                LocalDate hasil = tanggalPicker.getConverter().fromString(teks);
                if (hasil != null && hasil.isAfter(LocalDate.now())) {
                    LocalDate batas = LocalDate.now();
                    tanggalPicker.setValue(batas);
                    tanggalPicker.getEditor().setText(tanggalPicker.getConverter().toString(batas));
                    ConfirmController.peringatanTengah(
                        "Tanggal Tidak Valid",
                        "Tanggal pemesanan tidak boleh melebihi hari ini (" + Format.tanggal(batas) + ")."
                    );
                }
            }
        });
    }

    private void simpanDraft() {
        int berat = beratSpinner.getValue() == null ? 0 : beratSpinner.getValue();
        draft = new DraftPesanan(
            cariPelangganField.getText(),
            pelanggan,
            paketCombo.getValue(),
            berat,
            tanggalPicker.getValue(),
            List.copyOf(itemTable.getItems()),
            catatanArea.getText(),
            bayarSekarangButton.isSelected()
        );
    }

    private void pulihkanDraft() {
        DraftPesanan d = draft;
        draft = null;
        cariPelangganField.setText(d.cariPelanggan() == null ? "" : d.cariPelanggan());
        pelanggan = d.pelanggan();
        paketCombo.setValue(d.paket());
        beratSpinner.getValueFactory().setValue(Math.max(0, d.berat()));
        if (d.tanggal() != null) {
            tanggalPicker.setValue(d.tanggal());
        }
        itemTable.getItems().setAll(d.items());
        catatanArea.setText(d.catatan() == null ? "" : d.catatan());
        bayarSekarangButton.setSelected(d.bayarSekarang());
        bayarNantiButton.setSelected(!d.bayarSekarang());
        perbaruiRadio();
        tampilkanPelanggan();
        hitungTotal();
    }

    // ------------------------------------------------------------ pelanggan

    @FXML
    private void handleCariPelanggan() {
        String kunci = cariPelangganField.getText();
        if (kunci.isBlank()) {
            pelanggan = null;
            tampilkanError(pelangganError, "Isi id, nama, atau no HP pelanggan.");
        } else {
            try {
                pelanggan = pelangganDAO.cariSatu(kunci);
                tampilkanError(pelangganError, pelanggan == null ? "Pelanggan tidak ditemukan." : null);
            } catch (SQLException e) {
                pelanggan = null;
                Pesan.errorSql("Gagal mencari pelanggan", e);
            }
        }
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
        if (paket == null) {
            tampilkanError(itemError, "Pilih paket terlebih dahulu.");
            return;
        }
        // kalau spinner diketik manual, teksnya yang dicek (bisa huruf / 0 / minus)
        String beratTeks = beratSpinner.isEditable()
            ? beratSpinner.getEditor().getText()
            : String.valueOf(beratSpinner.getValue());
        try {
            // id detail dibuat database saat pesanan disimpan
            itemTable.getItems().add(pesananService.buatItem(paket, beratTeks));
        } catch (BeratTidakValidException e) {
            tampilkanError(itemError, e.getMessage());
            ConfirmController.peringatanTengah("Berat Tidak Valid", e.getMessage());
            return;
        }
        tampilkanError(itemError, null);
        paketCombo.setValue(null);
        beratSpinner.getValueFactory().setValue(0);
        beratSpinner.getEditor().setText("0");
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
        // hitungan lewat service (diskon dari interface Discount pelanggan)
        long subtotal = pesananService.hitungSubtotal(itemTable.getItems());
        double persen = pesananService.persenDiskon(pelanggan);
        long potongan = pesananService.hitungDiskon(pelanggan, subtotal);

        subtotalLabel.setText(Format.rupiah(subtotal));
        diskonTitle.setText(persen == 0 ? "Diskon" : "Diskon Level " + pelanggan.getNomorLevel() + " (" + (int) persen + "%)");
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

        String teksTanggal = tanggalPicker.getEditor().getText();
        if (teksTanggal != null && !teksTanggal.isBlank()) {
            LocalDate ketik = tanggalPicker.getConverter().fromString(teksTanggal);
            if (ketik != null) {
                tanggalPicker.setValue(ketik);
            }
        }
        LocalDate tgl = tanggalPicker.getValue();
        if (tgl == null) {
            ConfirmController.peringatanTengah("Tanggal Kosong", "Pilih tanggal pemesanan terlebih dahulu.");
            return;
        }
        if (tgl.isAfter(LocalDate.now())) {
            LocalDate batas = LocalDate.now();
            tanggalPicker.setValue(batas);
            ConfirmController.peringatanTengah(
                "Tanggal Tidak Valid",
                "Tanggal pemesanan tidak boleh melebihi hari ini (" + Format.tanggal(batas) + ")."
            );
            return;
        }
        if (Session.getPengguna() == null) {
            ConfirmController.peringatanTengah("Belum Login", "Silakan login ulang sebagai petugas.");
            return;
        }

        Pesanan pesanan;
        try {
            // hanya siapkan objek di memori (belum INSERT ke database sampai tombol "Lanjut" ditekan)
            pesanan = pesananService.siapkanPesanan(pelanggan, Session.getPengguna(), tgl,
                catatanArea.getText(), List.copyOf(itemTable.getItems()));
        } catch (SQLException e) {
            Pesan.errorSql("Gagal menyiapkan pesanan", e);
            return;
        }

        boolean bayarSekarang = bayarSekarangButton.isSelected();
        if (bayarSekarang) {
            DetailPesananController.tampilkanBayarLangsung(pesanan, () -> {
                try {
                    pesananService.simpanPesanan(pesanan);
                } catch (SQLException e) {
                    Pesan.errorSql("Gagal menyimpan pesanan", e);
                    return;
                }
                simpanDraft();
                PembayaranController.bukaDenganPesanan(pesanan.getId());
            });
        } else {
            RingkasanController.tampilkan(pesanan, false, () -> Navigator.goTo("daftar-pesanan"));
        }
    }

    private void tampilkanError(Label label, String pesan) {
        label.setText(pesan == null ? "" : pesan);
        label.setVisible(pesan != null);
        label.setManaged(pesan != null);
    }
}
