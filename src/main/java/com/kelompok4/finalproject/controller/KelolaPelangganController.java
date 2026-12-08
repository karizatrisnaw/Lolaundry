package com.kelompok4.finalproject.controller;

import java.sql.SQLException;
import java.util.List;

import com.kelompok4.finalproject.dao.PelangganDAO;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Pager;
import com.kelompok4.finalproject.util.Pesan;
import com.kelompok4.finalproject.util.TableHelper;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class KelolaPelangganController {

    @FXML private VBox sidebar;
    @FXML private SidebarController sidebarController;
    @FXML private TopBarController topBarController;
    @FXML private TextField cariField;
    @FXML private HBox pagerBox;

    @FXML private TableView<Pelanggan> pelangganTable;
    @FXML private TableColumn<Pelanggan, String> idCol;
    @FXML private TableColumn<Pelanggan, String> namaCol;
    @FXML private TableColumn<Pelanggan, String> hpCol;
    @FXML private TableColumn<Pelanggan, String> totalCol;
    @FXML private TableColumn<Pelanggan, String> levelCol;
    @FXML private TableColumn<Pelanggan, String> aksiCol;

    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private Pager<Pelanggan> pager;

    @FXML
    private void initialize() {
        sidebarController.setActive("kelola-pelanggan");
        topBarController.setJudulFitur("Kelola Pelanggan");
        DashboardSupport.pasangToggle(sidebar, topBarController);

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

    /** Menampilkan ulang tabel sesuai kata kunci pencarian (id, nama, atau no HP) dari database. */
    private void muatUlang() {
        try {
            List<Pelanggan> hasil = pelangganDAO.cari(cariField.getText());
            pager.setData(hasil);
        } catch (SQLException e) {
            pager.setData(List.of());
            Pesan.errorSql("Gagal memuat pelanggan", e);
        }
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
                try {
                    pelangganDAO.deleteBesertaRiwayat(pelanggan.getId());
                } catch (SQLException e) {
                    Pesan.errorSql("Gagal menghapus pelanggan", e);
                }
                muatUlang();
            });
    }
}
