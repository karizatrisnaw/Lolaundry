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

/**
 * Semua aturan bisnis pesanan dikumpulkan di sini.
 * Controller tidak menghitung sendiri dan tidak memanggil SQL; controller cukup memanggil service ini.
 *
 * Aturan:
 * 01 berat harus > 0                      -> BeratTidakValidException
 * 02 uang bayar tidak boleh kurang         -> PembayaranKurangException
 * 03 status hanya maju satu tahap          -> StatusTidakValidException
 * Diskon: hanya pelanggan yang meng-implement interface Discount (Lv1–Lv3) yang dapat potongan.
 */
public class PesananService {

    private final PesananDAO pesananDAO = new PesananDAO();

    // ------------------------------------------------------------ hitung

    /** Item baru dari form. Berat berupa teks dari input, jadi dicek angka dan > 0. */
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
        // konstruktor DetailPesanan sendiri yang melempar exception kalau berat <= 0
        return new DetailPesanan(null, null, paket, berat);
    }

    public long hitungSubtotal(List<DetailPesanan> items) {
        long total = 0;
        for (DetailPesanan d : items) {
            total += d.getTotalBiaya();
        }
        return total;
    }

    /** Potongan harga lewat interface Discount (polimorfisme). Lv0 tidak punya Discount -> 0. */
    public long hitungDiskon(Pelanggan pelanggan, long subtotal) {
        if (pelanggan instanceof Discount d) {
            return d.hitungDiskon(subtotal);
        }
        return 0;
    }

    public double persenDiskon(Pelanggan pelanggan) {
        return pelanggan instanceof Discount d ? d.getPersenDiskon() : 0;
    }

    public long hitungTotal(Pelanggan pelanggan, long subtotal) {
        return subtotal - hitungDiskon(pelanggan, subtotal);
    }

    // ------------------------------------------------------------ simpan

    /**
     * Siapkan objek pesanan baru di memori (dengan preview ID berikutnya) TANPA menyimpan ke database.
     * Dipakai untuk ditampilkan di pop-up Ringkasan / Detail sebelum pengguna menekan "Lanjut".
     */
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

    /** Simpan objek pesanan yang sudah dikonfirmasi pengguna ke database dalam satu transaksi. */
    public Pesanan simpanPesanan(Pesanan p) throws SQLException {
        pesananDAO.insert(p);
        return p;
    }

    /** Batalkan/hapus pesanan draft yang belum dibayar saat pengguna kembali ke Pesanan Baru. */
    public void batalkanDraftPesanan(String idPesanan) throws SQLException {
        pesananDAO.deleteBelumDibayar(idPesanan);
    }

    /**
     * Buat dan simpan pesanan baru (status Belum Diproses, Belum Dibayar).
     * Id pesanan & detail dibuat database di dalam satu transaksi.
     */
    public Pesanan buatPesanan(Pelanggan pelanggan, User petugas, LocalDate tanggal,
                               String catatan, List<DetailPesanan> items) throws SQLException {
        Pesanan p = siapkanPesanan(pelanggan, petugas, tanggal, catatan, items);
        return simpanPesanan(p);
    }

    /**
     * Ubah status. Aturan maju-satu-tahap dicek di Pesanan.ubahStatus (melempar StatusTidakValidException).
     * Kalau database gagal, status di objek dikembalikan seperti semula.
     */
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

    /**
     * Bayar pesanan. Mengembalikan kembalian.
     * Transfer dianggap uang pas. Pelanggan otomatis bertambah Total_Transaksi dan bisa naik level.
     */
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

    // ------------------------------------------------------------ baca

    public List<Pesanan> semuaPesanan() throws SQLException {
        return pesananDAO.getAll();
    }

    public Pesanan cari(String idPesanan) throws SQLException {
        return pesananDAO.getById(idPesanan == null ? null : idPesanan.trim().toUpperCase());
    }
}
