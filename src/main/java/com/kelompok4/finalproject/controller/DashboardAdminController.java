package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.model.StatusPesanan;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

public class DashboardAdminController {

    @FXML private VBox sidebar;
    @FXML private SidebarController sidebarController;
    @FXML private TopBarController topBarController;

    @FXML private Label pesananHariIniLabel;
    @FXML private Label pendapatanLabel;
    @FXML private Label totalPelangganLabel;
    @FXML private Label belumSelesaiLabel;
    @FXML private Label judulPesananBaru;

    @FXML private TableView<Pesanan> pesananTable;
    @FXML private TableColumn<Pesanan, String> idCol;
    @FXML private TableColumn<Pesanan, String> tanggalCol;
    @FXML private TableColumn<Pesanan, String> namaCol;
    @FXML private TableColumn<Pesanan, String> totalCol;
    @FXML private TableColumn<Pesanan, String> statusCol;
    @FXML private TableColumn<Pesanan, String> bayarCol;

    private final DataStore data = DataStore.getInstance();

    @FXML
    private void initialize() {
        sidebarController.setActive("dashboard-admin");
        DashboardSupport.pasangToggleSidebar(sidebar, topBarController);

        LocalDate hariIni = LocalDate.now();
        List<Pesanan> pesananHariIni = data.getPesananList().stream()
            .filter(p -> p.getTanggal().equals(hariIni))
            .toList();

        double pendapatanBulanIni = data.getPesananList().stream()
            .filter(p -> p.isLunas()
                && p.getTanggal().getMonth() == hariIni.getMonth()
                && p.getTanggal().getYear() == hariIni.getYear())
            .mapToDouble(Pesanan::getTotalBayar)
            .sum();

        long belumSelesai = data.getPesananList().stream()
            .filter(p -> p.getStatus() != StatusPesanan.SELESAI)
            .count();

        pesananHariIniLabel.setText(String.valueOf(pesananHariIni.size()));
        pendapatanLabel.setText(Format.rupiah(pendapatanBulanIni));
        totalPelangganLabel.setText(String.valueOf(data.getPelangganList().size()));
        belumSelesaiLabel.setText(String.valueOf(belumSelesai));
        judulPesananBaru.setText(pesananHariIni.size() + " Pesanan Baru");

        TableHelper.teks(idCol, Pesanan::getId);
        TableHelper.teks(tanggalCol, p -> Format.tanggal(p.getTanggal()));
        TableHelper.teks(namaCol, p -> p.getPelanggan().getNama());
        TableHelper.teks(totalCol, p -> Format.rupiah(p.getTotalBayar()));
        TableHelper.teks(statusCol, p -> p.getStatus().getLabel());
        TableHelper.badge(statusCol, p -> "badge-purple");
        TableHelper.teks(bayarCol, Pesanan::getStatusPembayaran);
        TableHelper.badge(bayarCol, p -> p.isLunas() ? "badge-green" : "badge-red");
        TableHelper.lebarKolom(pesananTable, 0.12, 0.12, 0.33, 0.13, 0.13, 0.17);

        pesananTable.getItems().setAll(pesananHariIni);
    }

    @FXML private void bukaPaket() { Navigator.goTo("kelola-paket"); }
    @FXML private void bukaPetugas() { Navigator.goTo("kelola-petugas"); }
    @FXML private void bukaPelanggan() { Navigator.goTo("kelola-pelanggan"); }
    @FXML private void bukaPesanan() { Navigator.goTo("daftar-pesanan"); }
    @FXML private void bukaLaporan() { Navigator.goTo("laporan"); }
}
