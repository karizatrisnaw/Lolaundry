package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Pager;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.util.List;

public class KelolaPelangganController {

    @FXML private SidebarController sidebarController;
    @FXML private TextField cariField;
    @FXML private HBox pagerBox;

    @FXML private TableView<Pelanggan> pelangganTable;
    @FXML private TableColumn<Pelanggan, String> idCol;
    @FXML private TableColumn<Pelanggan, String> namaCol;
    @FXML private TableColumn<Pelanggan, String> hpCol;
    @FXML private TableColumn<Pelanggan, String> totalCol;
    @FXML private TableColumn<Pelanggan, String> levelCol;
    @FXML private TableColumn<Pelanggan, String> aksiCol;

    private final DataStore data = DataStore.getInstance();
    private Pager<Pelanggan> pager;

    @FXML
    private void initialize() {
        sidebarController.setActive("kelola-pelanggan");

        TableHelper.teks(idCol, Pelanggan::getId);
        TableHelper.teks(namaCol, Pelanggan::getNama);
        TableHelper.teks(hpCol, Pelanggan::getNoHp);
        TableHelper.teks(totalCol, p -> Format.rupiahDesimal(p.getTotalTransaksi()));
        TableHelper.teks(levelCol, p -> "lvl " + p.getNomorLevel());
        TableHelper.aksiHapusUbah(aksiCol, "trash", "edit", this::hapus, this::ubah);
        TableHelper.lebarKolom(pelangganTable, 0.14, 0.21, 0.20, 0.19, 0.11, 0.15);

        pager = new Pager<>(pelangganTable, pagerBox, 9);
        cariField.textProperty().addListener((obs, lama, baru) -> muatUlang());
        muatUlang();
    }

    /** Menampilkan ulang tabel sesuai kata kunci pencarian. */
    private void muatUlang() {
        String kunci = cariField.getText().trim().toLowerCase();
        List<Pelanggan> hasil = data.getPelangganList().stream()
            .filter(p -> p.getNama().toLowerCase().contains(kunci) || p.getId().toLowerCase().contains(kunci))
            .toList();
        pager.setData(hasil);
    }

    @FXML
    private void handleTambah() {
        PelangganDialogController.tampilkan(null, this::muatUlang);
    }

    private void ubah(Pelanggan pelanggan) {
        PelangganDialogController.tampilkan(pelanggan, this::muatUlang);
    }

    private void hapus(Pelanggan pelanggan) {
        ConfirmController.tanyaHapus(
            "Hapus Pelanggan",
            "Menghapus pelanggan akan menghapus data diri dan seluruh riwayat transaksi yang dimiliki pelanggan. Level pelanggan akan direset.",
            "Hapus Pelanggan",
            () -> {
                data.getPelangganList().remove(pelanggan);
                muatUlang();
            });
    }
}
