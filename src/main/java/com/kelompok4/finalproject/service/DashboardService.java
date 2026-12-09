package com.kelompok4.finalproject.service;

import com.kelompok4.finalproject.dao.LaporanDAO;
import com.kelompok4.finalproject.dao.PelangganDAO;
import com.kelompok4.finalproject.dao.PesananDAO;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.model.StatusPesanan;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DashboardService {

    public record RingkasanAdmin(long pesananHariIni, long pendapatanBulanIni, long totalPelanggan,
                                 long belumSelesai, List<Pesanan> daftarHariIni) { }

    public record RingkasanPetugas(long diproses, long siapDiambil, long belumBayar, long selesai,
                                   List<Pesanan> terbaru) { }

    private final PesananDAO pesananDAO = new PesananDAO();
    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final LaporanDAO laporanDAO = new LaporanDAO();

    public RingkasanAdmin admin(LocalDate hariIni) throws SQLException {
        LocalDate awalBulan = hariIni.withDayOfMonth(1);
        LocalDate akhirBulan = hariIni.withDayOfMonth(hariIni.lengthOfMonth());
        return new RingkasanAdmin(
            laporanDAO.countByTanggal(hariIni, hariIni),
            laporanDAO.sumPendapatan(awalBulan, akhirBulan),
            pelangganDAO.count(),
            pesananDAO.countBelumSelesai(),
            pesananDAO.getByTanggal(hariIni, hariIni));
    }

    public RingkasanPetugas petugas(int jumlahTerbaru) throws SQLException {
        List<Pesanan> semua = pesananDAO.getAll();
        return new RingkasanPetugas(
            pesananDAO.countByStatus(StatusPesanan.SEDANG_DIPROSES),
            pesananDAO.countByStatus(StatusPesanan.SIAP_DIAMBIL),
            pesananDAO.countBelumBayar(),
            pesananDAO.countByStatus(StatusPesanan.SELESAI),
            semua.subList(0, Math.min(jumlahTerbaru, semua.size())));
    }
}
