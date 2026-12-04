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

import java.util.List;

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

    private final DataStore data = DataStore.getInstance();

    @FXML
    private void initialize() {
        sidebarController.setActive("dashboard-petugas");
        DashboardSupport.pasangToggleSidebar(sidebar, topBarController);

        List<Pesanan> semua = data.getPesananList();
        diprosesLabel.setText(String.valueOf(hitung(semua, StatusPesanan.SEDANG_DIPROSES)));
        siapLabel.setText(String.valueOf(hitung(semua, StatusPesanan.SIAP_DIAMBIL)));
        selesaiLabel.setText(String.valueOf(hitung(semua, StatusPesanan.SELESAI)));
        belumBayarLabel.setText(String.valueOf(semua.stream().filter(p -> !p.isLunas()).count()));

        TableHelper.teks(idCol, Pesanan::getId);
        TableHelper.teks(namaCol, p -> p.getPelanggan().getNama());
        TableHelper.teks(tanggalCol, p -> Format.tanggalPendek(p.getTanggal()));
        TableHelper.teks(totalCol, p -> Format.rupiahDesimal(p.getTotalBayar()));
        TableHelper.teks(statusCol, p -> p.getStatus().getLabel());
        TableHelper.tombol(aksiCol, "Lihat Detail", DetailPesananController::tampilkan);
        TableHelper.lebarKolom(pesananTable, 0.14, 0.20, 0.15, 0.18, 0.15, 0.18);

        // hanya 4 pesanan terbaru, sisanya lewat "Lihat Selengkapnya"
        pesananTable.getItems().setAll(semua.subList(0, Math.min(4, semua.size())));
    }

    private long hitung(List<Pesanan> daftar, StatusPesanan status) {
        return daftar.stream().filter(p -> p.getStatus() == status).count();
    }

    @FXML private void bukaPelanggan() { Navigator.goTo("kelola-pelanggan"); }
    @FXML private void bukaPesananBaru() { Navigator.goTo("pesanan-baru"); }
    @FXML private void bukaDaftarPesanan() { Navigator.goTo("daftar-pesanan"); }
    @FXML private void bukaPembayaran() { Navigator.goTo("pembayaran"); }
}
