package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.DetailPesanan;

import java.util.List;

/** Akses tabel detail_pesanan. */
public class DetailPesananDAO {

    public List<DetailPesanan> getByIdPesanan(String idPesanan) {
        // TODO: SELECT * FROM detail_pesanan WHERE Id_Pesanan=?, JOIN paket
        throw new UnsupportedOperationException("TODO: isi DetailPesananDAO.getByIdPesanan() — pakai com.kelompok4.finalproject.util.Koneksi (file util/Koneksi.java milikmu)");
    }

    public void insert(DetailPesanan detail) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi DetailPesananDAO.insert()");
    }

    public void deleteByIdPesanan(String idPesanan) {
        // TODO: DELETE FROM detail_pesanan WHERE Id_Pesanan=?
        throw new UnsupportedOperationException("TODO: isi DetailPesananDAO.deleteByIdPesanan()");
    }
}
