package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Pager;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.util.List;

public class KelolaPaketController {

    private static final String SEMUA = "Semua";

    @FXML private SidebarController sidebarController;
    @FXML private ComboBox<String> estimasiCombo;
    @FXML private TextField hargaMinField;
    @FXML private TextField hargaMaxField;
    @FXML private TextField cariField;
    @FXML private HBox pagerBox;

    @FXML private TableView<Paket> paketTable;
    @FXML private TableColumn<Paket, String> idCol;
    @FXML private TableColumn<Paket, String> namaCol;
    @FXML private TableColumn<Paket, String> hargaCol;
    @FXML private TableColumn<Paket, String> estimasiCol;
    @FXML private TableColumn<Paket, String> aksiCol;

    private final DataStore data = DataStore.getInstance();
    private Pager<Paket> pager;

    @FXML
    private void initialize() {
        sidebarController.setActive("kelola-paket");

        java.util.LinkedHashSet<String> opsi = new java.util.LinkedHashSet<>();
        opsi.add(SEMUA);
        data.getPaketList().forEach(p -> opsi.add(p.getEstimasiTeks()));
        estimasiCombo.getItems().setAll(opsi);
        estimasiCombo.setValue(SEMUA);

        TableHelper.teks(idCol, Paket::getId);
        TableHelper.teks(namaCol, Paket::getNama);
        TableHelper.teks(hargaCol, p -> Format.rupiah(p.getHargaPaket()) + "/Kg");
        TableHelper.teks(estimasiCol, Paket::getEstimasiTeks);
        TableHelper.aksiHapusUbah(aksiCol, "trash", "edit", this::hapus, this::ubah);
        TableHelper.lebarKolom(paketTable, 0.13, 0.29, 0.20, 0.23, 0.15);

        pager = new Pager<>(paketTable, pagerBox, 10);
        muatUlang();
    }

    /** Menerapkan filter estimasi, rentang harga, dan nama paket. */
    private void muatUlang() {
        String estimasi = estimasiCombo.getValue();
        double min = Format.parseAngka(hargaMinField.getText());
        double max = hargaMaxField.getText().isBlank() ? Double.MAX_VALUE : Format.parseAngka(hargaMaxField.getText());
        String kunci = cariField.getText().trim().toLowerCase();

        List<Paket> hasil = data.getPaketList().stream()
            .filter(p -> estimasi == null || estimasi.equals(SEMUA) || p.getEstimasiTeks().equals(estimasi))
            .filter(p -> p.getHargaPaket() >= min && p.getHargaPaket() <= max)
            .filter(p -> p.getNama().toLowerCase().contains(kunci) || p.getId().toLowerCase().contains(kunci))
            .toList();
        pager.setData(hasil);
        paketTable.refresh();
    }

    @FXML
    private void handleCari() {
        muatUlang();
    }

    @FXML
    private void handleReset() {
        estimasiCombo.setValue(SEMUA);
        hargaMinField.clear();
        hargaMaxField.clear();
        cariField.clear();
        muatUlang();
    }

    @FXML
    private void handleTambah() {
        PaketDialogController.tampilkan(null, this::muatUlang);
    }

    private void ubah(Paket paket) {
        PaketDialogController.tampilkan(paket, this::muatUlang);
    }

    private void hapus(Paket paket) {
        ConfirmController.tanyaHapus(
            "Hapus Paket",
            "Paket \"" + paket.getNama() + "\" akan dihapus dari daftar paket laundry.",
            "Hapus Paket",
            () -> {
                data.getPaketList().remove(paket);
                muatUlang();
            });
    }
}
