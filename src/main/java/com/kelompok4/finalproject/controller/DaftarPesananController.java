package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Pager;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

public class DaftarPesananController {

    @FXML private SidebarController sidebarController;
    @FXML private HBox pagerBox;

    @FXML private TableView<Pesanan> pesananTable;
    @FXML private TableColumn<Pesanan, String> idCol;
    @FXML private TableColumn<Pesanan, String> namaCol;
    @FXML private TableColumn<Pesanan, String> tanggalCol;
    @FXML private TableColumn<Pesanan, String> totalCol;
    @FXML private TableColumn<Pesanan, String> statusCol;
    @FXML private TableColumn<Pesanan, String> aksiCol;

    private Pager<Pesanan> pager;

    @FXML
    private void initialize() {
        sidebarController.setActive("daftar-pesanan");

        TableHelper.teks(idCol, Pesanan::getId);
        TableHelper.teks(namaCol, p -> p.getPelanggan().getNama());
        TableHelper.teks(tanggalCol, p -> Format.tanggalPendek(p.getTanggal()));
        TableHelper.teks(totalCol, p -> Format.rupiahDesimal(p.getTotalBayar()));
        TableHelper.teks(statusCol, p -> p.getStatus().getLabel());
        TableHelper.tombol(aksiCol, "Lihat Detail", p -> DetailPesananController.tampilkan(p, this::muatUlang));
        TableHelper.lebarKolom(pesananTable, 0.15, 0.22, 0.14, 0.18, 0.15, 0.16);

        pager = new Pager<>(pesananTable, pagerBox, 11);
        muatUlang();
    }

    private void muatUlang() {
        pager.setData(DataStore.getInstance().getPesananList());
        pesananTable.refresh();
    }
}
