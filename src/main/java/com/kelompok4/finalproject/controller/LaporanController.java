package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.dao.LaporanDAO.PendapatanPaket;
import com.kelompok4.finalproject.dao.LaporanDAO.PesananLevel;
import com.kelompok4.finalproject.dao.LaporanDAO.PesananPetugas;
import com.kelompok4.finalproject.dao.LaporanDAO.RekapHarian;
import com.kelompok4.finalproject.dao.LaporanDAO.Transaksi;
import com.kelompok4.finalproject.service.LaporanService;
import com.kelompok4.finalproject.service.LaporanService.JenisLaporan;
import com.kelompok4.finalproject.util.DropKategori;
import com.kelompok4.finalproject.util.Format;
import com.kelompok4.finalproject.util.Pesan;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Laporan pesanan & pendapatan dalam rentang tanggal, plus laporan JOIN (paket, petugas, level, transaksi). */
public class LaporanController {

    @FXML private VBox sidebar;
    @FXML private SidebarController sidebarController;
    @FXML private TopBarController topBarController;
    @FXML private DatePicker dariPicker;
    @FXML private DatePicker sampaiPicker;
    @FXML private ComboBox<JenisLaporan> jenisCombo;
    @FXML private Label jumlahLabel;
    @FXML private Label pendapatanLabel;
    @FXML private Label rataLabel;
    @FXML private Label rekapJudul;
    @FXML private GridPane rekapGrid;

    private final LaporanService laporanService = new LaporanService();

    /** Kartu ringkasan (jumlah, pendapatan, rata-rata) untuk periode yang dipilih. */
    private LaporanService.Laporan laporan;

    /** Isi CSV terakhir: baris pertama = header, sisanya data (sudah termasuk baris Total kalau ada). */
    private List<String[]> csvBaris = new ArrayList<>();
    private String namaFileCsv = "laporan-lolaundry.csv";

    @FXML
    private void initialize() {
        Format.pasangFormatTanggal(dariPicker);
        Format.pasangFormatTanggal(sampaiPicker);
        sidebarController.setActive("laporan");
        topBarController.setJudulFitur("Laporan");
        DashboardSupport.pasangToggle(sidebar, topBarController);

        jenisCombo.getItems().setAll(JenisLaporan.values());
        jenisCombo.setValue(JenisLaporan.REKAP_TANGGAL);
        DropKategori.pasang(jenisCombo);
        jenisCombo.valueProperty().addListener((o, lama, baru) -> {
            if (baru != null && laporan != null) {
                isiTabel();   // ganti jenis tanpa tekan Tampilkan lagi
            }
        });

        // default: dari pesanan pertama di database sampai hari ini, supaya data langsung terlihat
        LocalDate awal;
        try {
            awal = laporanService.tanggalAwalDefault();
        } catch (SQLException e) {
            awal = LocalDate.now().withDayOfMonth(1);
        }
        dariPicker.setValue(awal);
        sampaiPicker.setValue(LocalDate.now());
        handleTampilkan();
    }

    @FXML
    private void handleTampilkan() {
        LocalDate dari = dariPicker.getValue();
        LocalDate sampai = sampaiPicker.getValue();
        if (dari == null || sampai == null) {
            Pesan.error("Tanggal belum lengkap", "Isi tanggal \"Dari\" dan \"Sampai\" terlebih dahulu.");
            return;
        }
        try {
            laporan = laporanService.buat(dari, sampai);   // service menukar sendiri kalau terbalik
        } catch (SQLException e) {
            Pesan.errorSql("Gagal memuat laporan", e);
            return;
        }

        jumlahLabel.setText(String.valueOf(laporan.jumlahPesanan()));
        pendapatanLabel.setText(Format.rupiah(laporan.pendapatan()));
        rataLabel.setText(Format.rupiah(laporan.rataRata()));
        isiTabel();
    }

    /** Mengisi tabel sesuai Jenis Laporan yang sedang dipilih. */
    private void isiTabel() {
        if (laporan == null) {
            return;
        }
        DateTimeFormatter strip = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String rentang = " (" + laporan.dari().format(strip) + " s/d " + laporan.sampai().format(strip) + ")";
        JenisLaporan jenis = jenisCombo.getValue() == null ? JenisLaporan.REKAP_TANGGAL : jenisCombo.getValue();
        rekapJudul.setText(jenis + rentang);
        namaFileCsv = "laporan-" + jenis.name().toLowerCase().replace('_', '-') + ".csv";

        try {
            switch (jenis) {
                case PER_PAKET -> isiPerPaket();
                case PER_PETUGAS -> isiPerPetugas();
                case PER_LEVEL -> isiPerLevel();
                case DAFTAR_TRANSAKSI -> isiTransaksi();
                default -> isiRekapTanggal();
            }
        } catch (SQLException e) {
            Pesan.errorSql("Gagal memuat " + jenis, e);
        }
    }

    private void isiRekapTanggal() {
        aturKolom(38, 34, 28);
        mulaiTabel("Tanggal", "Jumlah Pesanan", "Pendapatan");
        int baris = 1;
        for (RekapHarian r : laporan.perTanggal()) {
            tambahBaris(baris++, "lap-cell",
                Format.tanggal(r.tanggal()),
                String.valueOf(r.jumlahPesanan()),
                Format.rupiah(r.pendapatan()));
            csvBaris.add(new String[]{Format.tanggal(r.tanggal()), String.valueOf(r.jumlahPesanan()), String.valueOf(r.pendapatan())});
        }
        tutupTotal(baris, "Total", String.valueOf(laporan.jumlahPesanan()), Format.rupiah(laporan.pendapatan()));
        csvBaris.add(new String[]{"Total", String.valueOf(laporan.jumlahPesanan()), String.valueOf(laporan.pendapatan())});
    }

    private void isiPerPaket() throws SQLException {
        List<PendapatanPaket> data = laporanService.pendapatanPerPaket(laporan.dari(), laporan.sampai());
        aturKolom(40, 18, 18, 24);
        mulaiTabel("Nama Paket", "Jumlah Item", "Berat (kg)", "Pendapatan");
        int baris = 1;
        long item = 0, berat = 0, pendapatan = 0;
        for (PendapatanPaket r : data) {
            tambahBaris(baris++, "lap-cell", r.namaPaket(), String.valueOf(r.jumlahItem()),
                String.valueOf(r.beratTotal()), Format.rupiah(r.pendapatan()));
            csvBaris.add(new String[]{r.namaPaket(), String.valueOf(r.jumlahItem()),
                String.valueOf(r.beratTotal()), String.valueOf(r.pendapatan())});
            item += r.jumlahItem();
            berat += r.beratTotal();
            pendapatan += r.pendapatan();
        }
        tutupTotal(baris, "Total", String.valueOf(item), String.valueOf(berat), Format.rupiah(pendapatan));
        csvBaris.add(new String[]{"Total", String.valueOf(item), String.valueOf(berat), String.valueOf(pendapatan)});
    }

    private void isiPerPetugas() throws SQLException {
        List<PesananPetugas> data = laporanService.pesananPerPetugas(laporan.dari(), laporan.sampai());
        aturKolom(40, 28, 32);
        mulaiTabel("Nama Petugas", "Jumlah Pesanan", "Pendapatan");
        int baris = 1;
        long jumlah = 0, pendapatan = 0;
        for (PesananPetugas r : data) {
            tambahBaris(baris++, "lap-cell", r.namaPetugas(), String.valueOf(r.jumlahPesanan()), Format.rupiah(r.pendapatan()));
            csvBaris.add(new String[]{r.namaPetugas(), String.valueOf(r.jumlahPesanan()), String.valueOf(r.pendapatan())});
            jumlah += r.jumlahPesanan();
            pendapatan += r.pendapatan();
        }
        tutupTotal(baris, "Total", String.valueOf(jumlah), Format.rupiah(pendapatan));
        csvBaris.add(new String[]{"Total", String.valueOf(jumlah), String.valueOf(pendapatan)});
    }

    private void isiPerLevel() throws SQLException {
        List<PesananLevel> data = laporanService.pesananPerLevel(laporan.dari(), laporan.sampai());
        aturKolom(25, 20, 27, 28);
        mulaiTabel("Level", "Jumlah Pesanan", "Total Diskon", "Pendapatan");
        int baris = 1;
        long jumlah = 0, diskon = 0, pendapatan = 0;
        for (PesananLevel r : data) {
            tambahBaris(baris++, "lap-cell", r.namaLevel(), String.valueOf(r.jumlahPesanan()),
                Format.rupiah(r.totalDiskon()), Format.rupiah(r.pendapatan()));
            csvBaris.add(new String[]{r.namaLevel(), String.valueOf(r.jumlahPesanan()),
                String.valueOf(r.totalDiskon()), String.valueOf(r.pendapatan())});
            jumlah += r.jumlahPesanan();
            diskon += r.totalDiskon();
            pendapatan += r.pendapatan();
        }
        tutupTotal(baris, "Total", String.valueOf(jumlah), Format.rupiah(diskon), Format.rupiah(pendapatan));
        csvBaris.add(new String[]{"Total", String.valueOf(jumlah), String.valueOf(diskon), String.valueOf(pendapatan)});
    }

    private void isiTransaksi() throws SQLException {
        List<Transaksi> data = laporanService.daftarTransaksi(laporan.dari(), laporan.sampai());
        aturKolom(12, 18, 22, 20, 14, 14);
        mulaiTabel("Id Pesanan", "Tanggal", "Nama Pelanggan", "Nama Petugas", "Total Bayar", "Status Bayar");
        int baris = 1;
        for (Transaksi r : data) {
            String status = r.statusBayar() == null ? "-" : r.statusBayar().getLabel();
            tambahBaris(baris++, "lap-cell",
                r.idPesanan(), Format.tanggal(r.tanggal()), r.namaPelanggan(), r.namaPetugas(),
                Format.rupiah(r.totalBayar()), status);
            csvBaris.add(new String[]{r.idPesanan(), Format.tanggal(r.tanggal()), r.namaPelanggan(),
                r.namaPetugas(), String.valueOf(r.totalBayar()), status});
        }
        // daftar transaksi tidak punya baris Total (campuran lunas & belum)
    }

    private void mulaiTabel(String... header) {
        rekapGrid.getChildren().clear();
        csvBaris = new ArrayList<>();
        csvBaris.add(header);
        tambahBaris(0, "lap-head", header);
    }

    private void tutupTotal(int baris, String... isi) {
        Label[] total = tambahBaris(baris, "lap-cell", isi);
        total[0].getStyleClass().setAll("label", "lap-total-label");
        for (Label l : total) {
            l.getStyleClass().add("lap-total");
        }
    }

    private void aturKolom(double... persen) {
        rekapGrid.getColumnConstraints().clear();
        for (double p : persen) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(p);
            rekapGrid.getColumnConstraints().add(c);
        }
    }

    private Label[] tambahBaris(int baris, String gaya, String... isi) {
        Label[] sel = new Label[isi.length];
        for (int kolom = 0; kolom < isi.length; kolom++) {
            Label l = new Label(isi[kolom]);
            l.getStyleClass().addAll(gaya, "lap-row-line");
            l.setMaxWidth(Double.MAX_VALUE);
            l.setWrapText(true);
            rekapGrid.add(l, kolom, baris);
            GridPane.setHalignment(l, kolom == 0 ? HPos.LEFT : HPos.LEFT);
            sel[kolom] = l;
        }
        return sel;
    }

    /** Menyimpan laporan yang sedang tampil ke file CSV (bisa dibuka di Excel). */
    @FXML
    private void handleEkspor() {
        if (csvBaris.isEmpty()) {
            Pesan.error("Belum ada data", "Tekan Tampilkan dulu sebelum mengekspor.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan");
        chooser.setInitialFileName(namaFileCsv);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = chooser.showSaveDialog(rekapGrid.getScene().getWindow());
        if (file == null) {
            return;
        }
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            for (String[] baris : csvBaris) {
                out.println(String.join(";", baris));
            }
        } catch (IOException ex) {
            Pesan.error("Gagal menyimpan file", ex.getMessage());
        }
    }
}
