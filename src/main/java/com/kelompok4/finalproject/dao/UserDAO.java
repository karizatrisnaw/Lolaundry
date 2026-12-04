package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.User;

import java.util.List;

/**
 * Akses tabel users (admin dan petugas dalam satu tabel).
 * Latihan: login lewat Username + Password_User. Lihat util.Koneksi milikmu.
 */
public class UserDAO {

    public List<User> getAll() {
        // TODO: SELECT * FROM users, mapping Role_User lewat RoleUser.fromDb(...)
        throw new UnsupportedOperationException("TODO: isi UserDAO.getAll() — pakai com.kelompok4.finalproject.util.Koneksi (file util/Koneksi.java milikmu)");
    }

    public User findById(String idUser) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi UserDAO.findById()");
    }

    /**
     * Cari user yang Username dan Password_User-nya cocok.
     * Ingat: nilai Username di dump sering diawali @, misalnya @adminlola.
     */
    public User login(String username, String password) {
        // TODO: SELECT * FROM users WHERE (Username = ? OR Username = ?) AND Password_User = ?
        //       atau ambil baris lalu pakai User.cocok(username, password)
        throw new UnsupportedOperationException("TODO: isi UserDAO.login() — pakai com.kelompok4.finalproject.util.Koneksi (file util/Koneksi.java milikmu)");
    }

    public void insert(User user) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi UserDAO.insert()");
    }

    public void update(User user) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi UserDAO.update()");
    }

    public void delete(String idUser) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi UserDAO.delete()");
    }
}
