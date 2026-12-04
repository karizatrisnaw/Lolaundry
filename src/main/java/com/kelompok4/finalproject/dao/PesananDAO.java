package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.Pesanan;

import java.util.List;

/**
 * Akses tabel pesanan.
 * Latihan lanjutan: simpan pesanan + baris detail_pesanan dalam SATU transaksi
 * (commit kalau semua berhasil, rollback kalau ada yang gagal).
 * Lihat util.Koneksi milikmu.
 */
public class PesananDAO {

    public List<Pesanan> getAll() {
        // TODO: SELECT pesanan, gabungkan pelanggan, user, dan list detail
        throw new UnsupportedOperationException("TODO: isi PesananDAO.getAll() — pakai com.kelompok4.finalproject.util.Koneksi (file util/Koneksi.java milikmu)");
    }

    public Pesanan findById(String idPesanan) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi PesananDAO.findById()");
    }

    /**
     * Simpan header pesanan saja (tanpa detail).
     * Status_Bayar: pakai statusBayar.toDb() karena dump memakai typo 'Belum DIbayar'.
     */
    public void insert(Pesanan pesanan) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi PesananDAO.insert()");
    }

    public void update(Pesanan pesanan) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi PesananDAO.update()");
    }

    public void delete(String idPesanan) {
        // TODO: hapus detail_pesanan dulu (FK), baru hapus pesanan
        throw new UnsupportedOperationException("TODO: isi PesananDAO.delete()");
    }

    /**
     * Insert pesanan beserta semua detail-nya secara atomik.
     * conn.setAutoCommit(false); ... commit / rollback.
     */
    public void insertDenganDetail(Pesanan pesanan) {
        // TODO: transaksi JDBC — lihat latihan di util.Koneksi milikmu
        throw new UnsupportedOperationException("TODO: isi PesananDAO.insertDenganDetail()");
    }
}
