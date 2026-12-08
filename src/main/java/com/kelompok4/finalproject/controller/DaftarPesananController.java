package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.service.PesananService;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Pager;
import com.kelompok4.finalproject.util.Pesan;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

public class DaftarPesananController {

    @FXML private VBox sidebar;
    @FXML private SidebarController sidebarController;
    @FXML private TopBarController topBarController;
    @FXML private HBox pagerBox;

    @FXML private TableView<Pesanan> pesananTable;
    @FXML private TableColumn<Pesanan, String> idCol;
    @FXML private TableColumn<Pesanan, String> namaCol;
    @FXML private TableColumn<Pesanan, String> tanggalCol;
    @FXML private TableColumn<Pesanan, String> totalCol;
    @FXML private TableColumn<Pesanan, String> statusCol;
    @FXML private TableColumn<Pesanan, String> aksiCol;

    private final PesananService pesananService = new PesananService();
    private Pager<Pesanan> pager;

    @FXML
    private void initialize() {
        sidebarController.setActive("daftar-pesanan");
        topBarController.setJudulFitur("Daftar Pesanan");
        DashboardSupport.pasangToggle(sidebar, topBarController);

        TableHelper.teks(idCol, Pesanan::getId);
        TableHelper.teks(namaCol, p -> p.getPelanggan().getNama());
        TableHelper.teks(tanggalCol, p -> Format.tanggalPendek(p.getTanggal()));
        TableHelper.teks(totalCol, p -> Format.rupiahDesimal(p.getTotalBayar()));
        TableHelper.teksWrap(statusCol, p -> p.getStatus().getLabel());
        TableHelper.tombol(aksiCol, "Lihat Detail", p -> DetailPesananController.tampilkan(p, this::muatUlang));
        TableHelper.lebarKolom(pesananTable, 0.12, 0.22, 0.12, 0.18, 0.21, 0.15);

        pager = new Pager<>(pesananTable, pagerBox, 11);
        pesananTable.getItems().addListener((javafx.collections.ListChangeListener<Pesanan>) c -> sesuaikanTinggiTabel());
        muatUlang();
    }

    private void sesuaikanTinggiTabel() {
        int jumlahBaris = pesananTable.getItems().size();
        double tinggiSel = pesananTable.getFixedCellSize() > 0 ? pesananTable.getFixedCellSize() : 40;
        double tinggi = jumlahBaris == 0 ? 160 : (56 + jumlahBaris * tinggiSel + 2);
        pesananTable.setMinHeight(tinggi);
        pesananTable.setPrefHeight(tinggi);
        pesananTable.setMaxHeight(tinggi);
    }

    private void muatUlang() {
        try {
            pager.setData(pesananService.semuaPesanan());
        } catch (SQLException e) {
            pager.setData(List.of());
            Pesan.errorSql("Gagal memuat pesanan", e);
        }
        sesuaikanTinggiTabel();
        pesananTable.refresh();
    }
}
