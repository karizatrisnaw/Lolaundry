package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.service.DashboardService;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Navigator;
import com.kelompok4.finalproject.util.Pesan;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;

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

    private final DashboardService dashboardService = new DashboardService();

    @FXML
    private void initialize() {
        sidebarController.setActive("dashboard-admin");
        DashboardSupport.pasangToggleSidebar(sidebar, topBarController);


        TableHelper.teks(idCol, Pesanan::getId);
        TableHelper.teks(tanggalCol, p -> Format.tanggal(p.getTanggal()));
        TableHelper.teks(namaCol, p -> p.getPelanggan().getNama());
        TableHelper.teks(totalCol, p -> Format.rupiah(p.getTotalBayar()));
        TableHelper.teks(statusCol, p -> p.getStatus().getLabel());
        TableHelper.badge(statusCol, p -> "badge-purple");
        TableHelper.teks(bayarCol, Pesanan::getStatusPembayaran);
        TableHelper.badge(bayarCol, p -> p.isLunas() ? "badge-green" : "badge-red");
        TableHelper.lebarKolom(pesananTable, 0.12, 0.12, 0.33, 0.13, 0.13, 0.17);

        // semua angka dari database: pesanan hari ini, pendapatan bulan ini (yang sudah dibayar)
        try {
            DashboardService.RingkasanAdmin r = dashboardService.admin(LocalDate.now());
            pesananHariIniLabel.setText(String.valueOf(r.pesananHariIni()));
            pendapatanLabel.setText(Format.rupiah(r.pendapatanBulanIni()));
            totalPelangganLabel.setText(String.valueOf(r.totalPelanggan()));
            belumSelesaiLabel.setText(String.valueOf(r.belumSelesai()));
            judulPesananBaru.setText(r.pesananHariIni() + " Pesanan Baru");
            pesananTable.getItems().setAll(r.daftarHariIni());
        } catch (SQLException e) {
            Pesan.errorSql("Gagal memuat dashboard", e);
        }
    }

    @FXML private void bukaPaket() { Navigator.goTo("kelola-paket"); }
    @FXML private void bukaPetugas() { Navigator.goTo("kelola-petugas"); }
    @FXML private void bukaPelanggan() { Navigator.goTo("kelola-pelanggan"); }
    @FXML private void bukaPesanan() { Navigator.goTo("daftar-pesanan"); }
    @FXML private void bukaLaporan() { Navigator.goTo("laporan"); }
}
