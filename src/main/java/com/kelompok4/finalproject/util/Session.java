package com.kelompok4.finalproject.util;

import com.kelompok4.finalproject.model.RoleUser;
import com.kelompok4.finalproject.model.User;

/** Menyimpan siapa yang sedang login (baris tabel users). */
public final class Session {
    private static User penggunaAktif;

    private Session() { }

    public static User getPengguna() { return penggunaAktif; }
    public static void setPengguna(User user) { penggunaAktif = user; }

    public static boolean isAdmin() {
        return penggunaAktif != null && penggunaAktif.getRoleUser() == RoleUser.ADMIN;
    }

    public static void logout() {
        penggunaAktif = null;
        com.kelompok4.finalproject.controller.PesananBaruController.hapusDraft();
    }
}
