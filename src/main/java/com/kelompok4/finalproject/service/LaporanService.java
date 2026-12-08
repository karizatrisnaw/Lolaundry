package com.kelompok4.finalproject.service;

import com.kelompok4.finalproject.dao.LaporanDAO;
import com.kelompok4.finalproject.dao.LaporanDAO.PendapatanPaket;
import com.kelompok4.finalproject.dao.LaporanDAO.PesananLevel;
import com.kelompok4.finalproject.dao.LaporanDAO.PesananPetugas;
import com.kelompok4.finalproject.dao.LaporanDAO.RekapHarian;
import com.kelompok4.finalproject.dao.LaporanDAO.Transaksi;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Laporan pendapatan per periode. Query-nya dikerjakan LaporanDAO
 * (termasuk yang memakai JOIN ke paket, users, pelanggan, dan level).
 * Pendapatan hanya dari pesanan yang Status_Bayar-nya Sudah Dibayar.
 */
public class LaporanService {

    /**
     * Pilihan "Jenis Laporan" di layar admin.
     * toString() dipakai ComboBox, jadi teksnya langsung tampil di dropdown.
     */
    public enum JenisLaporan {
        REKAP_TANGGAL("Rekap per Tanggal"),
        PER_PAKET("Pendapatan per Paket"),
        PER_PETUGAS("Pesanan per Petugas"),
        PER_LEVEL("Pesanan per Level"),
        DAFTAR_TRANSAKSI("Daftar Transaksi");

        private final String label;
        JenisLaporan(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    /** Hasil kartu ringkasan + rekap per tanggal (tampilan default). */
    public record Laporan(LocalDate dari, LocalDate sampai, long jumlahPesanan, long pendapatan,
                          List<RekapHarian> perTanggal) {
        /** Rata-rata pendapatan per pesanan (pesanan yang belum dibayar ikut dihitung sebagai pembagi). */
        public long rataRata() {
            return jumlahPesanan == 0 ? 0 : pendapatan / jumlahPesanan;
        }
    }

    private final LaporanDAO laporanDAO = new LaporanDAO();

    /** Kalau tanggal terbalik, ditukar dulu supaya dari <= sampai. */
    public LocalDate[] normalisasi(LocalDate dari, LocalDate sampai) {
        if (dari.isAfter(sampai)) {
            return new LocalDate[]{sampai, dari};
        }
        return new LocalDate[]{dari, sampai};
    }

    public Laporan buat(LocalDate dari, LocalDate sampai) throws SQLException {
        LocalDate[] t = normalisasi(dari, sampai);
        dari = t[0];
        sampai = t[1];
        List<RekapHarian> baris = laporanDAO.getRekapPerTanggal(dari, sampai);
        long jumlah = laporanDAO.countByTanggal(dari, sampai);
        long pendapatan = laporanDAO.sumPendapatan(dari, sampai);
        return new Laporan(dari, sampai, jumlah, pendapatan, baris);
    }

    public List<PendapatanPaket> pendapatanPerPaket(LocalDate dari, LocalDate sampai) throws SQLException {
        LocalDate[] t = normalisasi(dari, sampai);
        return laporanDAO.pendapatanPerPaket(t[0], t[1]);
    }

    public List<PesananPetugas> pesananPerPetugas(LocalDate dari, LocalDate sampai) throws SQLException {
        LocalDate[] t = normalisasi(dari, sampai);
        return laporanDAO.pesananPerPetugas(t[0], t[1]);
    }

    public List<PesananLevel> pesananPerLevel(LocalDate dari, LocalDate sampai) throws SQLException {
        LocalDate[] t = normalisasi(dari, sampai);
        return laporanDAO.pesananPerLevel(t[0], t[1]);
    }

    public List<Transaksi> daftarTransaksi(LocalDate dari, LocalDate sampai) throws SQLException {
        LocalDate[] t = normalisasi(dari, sampai);
        return laporanDAO.daftarTransaksi(t[0], t[1]);
    }

    public long pendapatan(LocalDate dari, LocalDate sampai) throws SQLException {
        LocalDate[] t = normalisasi(dari, sampai);
        return laporanDAO.sumPendapatan(t[0], t[1]);
    }

    public long jumlahPesanan(LocalDate dari, LocalDate sampai) throws SQLException {
        LocalDate[] t = normalisasi(dari, sampai);
        return laporanDAO.countByTanggal(t[0], t[1]);
    }

    /** Default awal filter: tanggal pesanan pertama di database (atau awal bulan ini kalau kosong). */
    public LocalDate tanggalAwalDefault() throws SQLException {
        LocalDate pertama = laporanDAO.tanggalPertama();
        LocalDate awalBulan = LocalDate.now().withDayOfMonth(1);
        return pertama == null || pertama.isAfter(awalBulan) ? awalBulan : pertama;
    }
}
