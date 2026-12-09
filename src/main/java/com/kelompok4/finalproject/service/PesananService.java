package com.kelompok4.finalproject.service;

import com.kelompok4.finalproject.dao.PesananDAO;
import com.kelompok4.finalproject.exception.BeratTidakValidException;
import com.kelompok4.finalproject.exception.PembayaranKurangException;
import com.kelompok4.finalproject.exception.StatusTidakValidException;
import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Discount;
import com.kelompok4.finalproject.model.MetodePembayaran;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.model.StatusPesanan;
import com.kelompok4.finalproject.model.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PesananService {

    private final PesananDAO pesananDAO = new PesananDAO();

    public DetailPesanan buatItem(Paket paket, String beratTeks) throws BeratTidakValidException {
        if (paket == null) {
            throw new BeratTidakValidException("Pilih paket terlebih dahulu.");
        }
        int berat;
        try {
            berat = Integer.parseInt(beratTeks == null ? "" : beratTeks.trim());
        } catch (NumberFormatException e) {
            throw new BeratTidakValidException("Berat harus berupa angka bulat (kg).");
        }
        return buatItem(paket, berat);
    }

    public DetailPesanan buatItem(Paket paket, int berat) throws BeratTidakValidException {
        return new DetailPesanan(null, null, paket, berat);
    }

    public long hitungSubtotal(List<DetailPesanan> items) {
        long total = 0;
        for (DetailPesanan d : items) {
            total += d.getTotalBiaya();
        }
        return total;
    }

    public long hitungDiskon(Pelanggan pelanggan, long subtotal) {
        if (pelanggan instanceof Discount d) {
            return d.hitungDiskon(subtotal);
        }
        return 0;
    }

    public int persenDiskon(Pelanggan pelanggan) {
        return pelanggan instanceof Discount d ? d.getPersenDiskon() : 0;
    }

    public long hitungTotal(Pelanggan pelanggan, long subtotal) {
        return subtotal - hitungDiskon(pelanggan, subtotal);
    }

    public Pesanan siapkanPesanan(Pelanggan pelanggan, User petugas, LocalDate tanggal,
                                  String catatan, List<DetailPesanan> items) throws SQLException {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pilih pelanggan terlebih dahulu.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu paket.");
        }
        String previewId = pesananDAO.generateNextId();
        Pesanan p = new Pesanan(previewId, pelanggan, petugas, tanggal == null ? LocalDate.now() : tanggal);
        for (DetailPesanan d : items) {
            p.tambahDetail(d);
        }
        p.setCatatan(catatan == null || catatan.isBlank() ? "-" : catatan.trim());
        p.setTotalBiaya(hitungSubtotal(items));
        p.setPotonganHarga(hitungDiskon(pelanggan, p.getTotalBiaya()));
        p.setTotalBayar(p.getTotalBiaya() - p.getPotonganHarga());
        return p;
    }

    public Pesanan simpanPesanan(Pesanan p) throws SQLException {
        pesananDAO.insert(p);
        return p;
    }

    public void batalkanDraftPesanan(String idPesanan) throws SQLException {
        pesananDAO.deleteBelumDibayar(idPesanan);
    }

    public Pesanan buatPesanan(Pelanggan pelanggan, User petugas, LocalDate tanggal,
                               String catatan, List<DetailPesanan> items) throws SQLException {
        Pesanan p = siapkanPesanan(pelanggan, petugas, tanggal, catatan, items);
        return simpanPesanan(p);
    }

    public void ubahStatus(Pesanan p, StatusPesanan baru) throws StatusTidakValidException, SQLException {
        StatusPesanan lama = p.getStatusPesanan();
        if (baru == null || baru == lama) {
            return;
        }
        p.ubahStatus(baru);
        try {
            pesananDAO.updateStatus(p.getIdPesanan(), baru);
        } catch (SQLException e) {
            p.setStatusPesanan(lama);
            throw e;
        }
    }

    public long bayar(Pesanan p, long uangDiterima, MetodePembayaran metode)
            throws PembayaranKurangException, SQLException {
        if (p.isLunas()) {
            throw new PembayaranKurangException("Pesanan " + p.getIdPesanan() + " sudah lunas.");
        }
        long uang = metode == MetodePembayaran.TRANSFER ? p.getTotalBayar() : uangDiterima;
        p.validasiUangDiterima(uang);
        pesananDAO.updateBayar(p);
        p.setLunas(true);
        p.setMetode(metode);
        return uang - p.getTotalBayar();
    }

    public List<Pesanan> semuaPesanan() throws SQLException {
        return pesananDAO.getAll();
    }

    public Pesanan cari(String idPesanan) throws SQLException {
        return pesananDAO.getById(idPesanan == null ? null : idPesanan.trim().toUpperCase());
    }
}
