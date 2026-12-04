package com.kelompok4.finalproject.dao;

import java.util.List;

import com.kelompok4.finalproject.model.Paket;

/**
 * Akses tabel paket.
 * Kerangka kosong — isi method-nya isi sendiri; koneksi lewat com.kelompok4.finalproject.util.Koneksi.
 * Jangan panggil class ini dari controller sebelum method-nya diisi.
 */
public class PaketDAO {

    /** SELECT * FROM paket. */
    public List<Paket> getAll() {
        // TODO: PreparedStatement, ResultSet, mapping ke new Paket(...)
        throw new UnsupportedOperationException("TODO: isi PaketDAO.getAll() — pakai com.kelompok4.finalproject.util.Koneksi (file util/Koneksi.java milikmu)");
    }

    /** SELECT * FROM paket WHERE Id_Paket = ? */
    public Paket findById(String idPaket) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi PaketDAO.findById()");
    }

    /** INSERT INTO paket (Id_Paket, Nama_Paket, Harga_Paket, Estimasi_Pengerjaan) VALUES (?,?,?,?) */
    public void insert(Paket paket) {
        // TODO: JANGAN gabung nilai ke SQL string; pakai PreparedStatement dan setString/setLong/setInt
        throw new UnsupportedOperationException("TODO: isi PaketDAO.insert()");
    }

    /** UPDATE paket SET Nama_Paket=?, Harga_Paket=?, Estimasi_Pengerjaan=? WHERE Id_Paket=? */
    public void update(Paket paket) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi PaketDAO.update()");
    }

    /** DELETE FROM paket WHERE Id_Paket=? */
    public void delete(String idPaket) {
        // TODO
        throw new UnsupportedOperationException("TODO: isi PaketDAO.delete()");
    }
}
