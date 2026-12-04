package com.kelompok4.finalproject.controller;

import com.kelompok4.finalproject.data.DataStore;
import com.kelompok4.finalproject.model.RoleUser;
import com.kelompok4.finalproject.model.User;
import com.kelompok4.finalproject.util.Pager;
import com.kelompok4.finalproject.util.TableHelper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

public class KelolaPetugasController {

    @FXML private SidebarController sidebarController;
    @FXML private HBox pagerBox;

    @FXML private TableView<User> petugasTable;
    @FXML private TableColumn<User, String> idCol;
    @FXML private TableColumn<User, String> namaCol;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, String> hpCol;
    @FXML private TableColumn<User, String> emailCol;
    @FXML private TableColumn<User, String> passwordCol;

    @FXML
    private void initialize() {
        sidebarController.setActive("kelola-petugas");

        TableHelper.teks(idCol, User::getId);
        TableHelper.teks(namaCol, User::getNama);
        TableHelper.teks(usernameCol, u -> u.getUsername().startsWith("@") ? u.getUsername() : "@" + u.getUsername());
        TableHelper.teks(hpCol, User::getNoHp);
        TableHelper.teks(emailCol, User::getEmail);
        TableHelper.teks(passwordCol, User::getPassword);
        TableHelper.lebarKolom(petugasTable, 0.12, 0.20, 0.17, 0.17, 0.21, 0.13);

        Pager<User> pager = new Pager<>(petugasTable, pagerBox, 9);
        pager.setData(DataStore.getInstance().getPetugasList());
    }
}
