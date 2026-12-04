package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.Pelanggan;

import java.util.List;

/**
 * Akses tabel pelanggan.
 * Latihan: getAll memakai JOIN ke tabel level supaya objek Level ikut terisi.
 * Lihat util.Koneksi milikmu.
 */
public class PelangganDAO {

    /**
     * Ambil semua pelanggan beserta data level-nya.
     * Disarankan: SELECT p.*, l.NamaLevel, l.Discount, l.MinTransaksi
     *             FROM pelanggan p LEFT JOIN level l ON p.Id_Level = l.Id_Level
     */
    public List<Pelanggan> getAll() {
        // TODO: JOIN level, new Pelanggan(..., new Level(...), ...)
        throw new UnsupportedOperationException("TODO: isi PelangganDAO.getAll() — pakai com.kelompok4.finalproject.util.Koneksi (file util/Koneksi.java milikmu)");
    }

    public Pelanggan findById(String idPelanggan) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi PelangganDAO.findById()");
    }

    public void insert(Pelanggan pelanggan) {
        // TODO: INSERT, kolom Id_Level ambil dari pelanggan.getIdLevel()
        throw new UnsupportedOperationException("TODO: isi PelangganDAO.insert()");
    }

    public void update(Pelanggan pelanggan) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi PelangganDAO.update()");
    }

    public void delete(String idPelanggan) {
        // TODO: perhatikan FK dari tabel pesanan (hapus pesanan dulu, atau batasi di UI)
        throw new UnsupportedOperationException("TODO: isi PelangganDAO.delete()");
    }
}
