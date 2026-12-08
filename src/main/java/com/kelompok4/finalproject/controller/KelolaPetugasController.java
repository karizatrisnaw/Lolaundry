package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.dao.UserDAO;
import com.kelompok4.finalproject.model.User;
import com.kelompok4.finalproject.util.Pager;
import com.kelompok4.finalproject.util.Pesan;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Kelola Petugas (khusus admin): lihat, cari, tambah, ubah, hapus petugas dari tabel users. */
public class KelolaPetugasController {

    @FXML private VBox sidebar;
    @FXML private SidebarController sidebarController;
    @FXML private TopBarController topBarController;
    @FXML private TextField cariField;
    @FXML private HBox pagerBox;

    @FXML private TableView<User> petugasTable;
    @FXML private TableColumn<User, String> idCol;
    @FXML private TableColumn<User, String> namaCol;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, String> hpCol;
    @FXML private TableColumn<User, String> emailCol;
    @FXML private TableColumn<User, String> aksiCol;

    private final UserDAO userDAO = new UserDAO();
    private List<User> semua = new ArrayList<>();
    private Pager<User> pager;

    @FXML
    private void initialize() {
        sidebarController.setActive("kelola-petugas");
        topBarController.setJudulFitur("Kelola Petugas");
        DashboardSupport.pasangToggle(sidebar, topBarController);

        TableHelper.teks(idCol, User::getId);
        TableHelper.teks(namaCol, User::getNama);
        TableHelper.teks(usernameCol, u -> UserDAO.denganAt(u.getUsername()));
        TableHelper.teks(hpCol, User::getNoHp);
        TableHelper.teks(emailCol, User::getEmail);
        // kolom Aksi: ikon & ukuran sama persis dengan Kelola Pelanggan
        TableHelper.aksiHapusUbah(aksiCol, "trash", "edit", this::hapus, this::ubah);
        TableHelper.lebarKolom(petugasTable, 0.12, 0.21, 0.18, 0.18, 0.21, 0.10);

        pager = new Pager<>(petugasTable, pagerBox, 9);
        cariField.textProperty().addListener((obs, lama, baru) -> saring());
        muatUlang();
    }

    /** Ambil ulang dari database. */
    private void muatUlang() {
        try {
            semua = userDAO.getAllPetugas();
        } catch (SQLException e) {
            semua = new ArrayList<>();
            Pesan.errorSql("Gagal memuat petugas", e);
        }
        saring();
    }

    /** Saring sesuai kata kunci tanpa query ulang. */
    private void saring() {
        String k = cariField.getText().trim().toLowerCase();
        pager.setData(semua.stream()
            .filter(u -> k.isEmpty()
                || u.getNama().toLowerCase().contains(k)
                || u.getId().toLowerCase().contains(k)
                || u.getUsername().toLowerCase().contains(k))
            .toList());
    }

    @FXML
    private void handleTambah() {
        PetugasDialogController.tampilkan(null, this::muatUlang);
    }

    private void ubah(User petugas) {
        PetugasDialogController.tampilkan(petugas, this::muatUlang);
    }

    private void hapus(User petugas) {
        ConfirmController.tanyaHapus(
            "Hapus Petugas",
            "Petugas " + petugas.getNama() + " (" + UserDAO.denganAt(petugas.getUsername()) + ") akan dihapus dan tidak bisa login lagi. "
                + "Petugas yang sudah pernah mencatat pesanan tidak bisa dihapus.",
            "Hapus Petugas",
            () -> {
                try {
                    userDAO.deletePetugas(petugas.getIdUser());
                } catch (SQLException e) {
                    Pesan.errorSql("Gagal menghapus petugas", e);
                }
                muatUlang();
            });
    }
}
