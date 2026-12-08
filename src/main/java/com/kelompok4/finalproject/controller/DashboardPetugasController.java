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

public class DashboardPetugasController {

    @FXML private VBox sidebar;
    @FXML private SidebarController sidebarController;
    @FXML private TopBarController topBarController;

    @FXML private Label diprosesLabel;
    @FXML private Label siapLabel;
    @FXML private Label belumBayarLabel;
    @FXML private Label selesaiLabel;

    @FXML private TableView<Pesanan> pesananTable;
    @FXML private TableColumn<Pesanan, String> idCol;
    @FXML private TableColumn<Pesanan, String> namaCol;
    @FXML private TableColumn<Pesanan, String> tanggalCol;
    @FXML private TableColumn<Pesanan, String> totalCol;
    @FXML private TableColumn<Pesanan, String> statusCol;
    @FXML private TableColumn<Pesanan, String> aksiCol;

    private final DashboardService dashboardService = new DashboardService();

    @FXML
    private void initialize() {
        sidebarController.setActive("dashboard-petugas");
        DashboardSupport.pasangToggleSidebar(sidebar, topBarController);

        TableHelper.teks(idCol, Pesanan::getId);
        TableHelper.teks(namaCol, p -> p.getPelanggan().getNama());
        TableHelper.teks(tanggalCol, p -> Format.tanggalPendek(p.getTanggal()));
        TableHelper.teks(totalCol, p -> Format.rupiahDesimal(p.getTotalBayar()));
        TableHelper.teks(statusCol, p -> p.getStatus().getLabel());
        TableHelper.tombol(aksiCol, "Lihat Detail", p -> DetailPesananController.tampilkan(p, this::muat));
        TableHelper.lebarKolom(pesananTable, 0.14, 0.20, 0.15, 0.18, 0.15, 0.18);

        muat();
    }

    /** Angka kartu dari database + 4 pesanan terbaru (sisanya lewat "Lihat Selengkapnya"). */
    private void muat() {
        try {
            DashboardService.RingkasanPetugas r = dashboardService.petugas(4);
            diprosesLabel.setText(String.valueOf(r.diproses()));
            siapLabel.setText(String.valueOf(r.siapDiambil()));
            belumBayarLabel.setText(String.valueOf(r.belumBayar()));
            selesaiLabel.setText(String.valueOf(r.selesai()));
            pesananTable.getItems().setAll(r.terbaru());
        } catch (SQLException e) {
            Pesan.errorSql("Gagal memuat dashboard", e);
        }
    }

    @FXML private void bukaPelanggan() { Navigator.goTo("kelola-pelanggan"); }
    @FXML private void bukaPesananBaru() { Navigator.goTo("pesanan-baru"); }
    @FXML private void bukaDaftarPesanan() { Navigator.goTo("daftar-pesanan"); }
    @FXML private void bukaPembayaran() { Navigator.goTo("pembayaran"); }
}
