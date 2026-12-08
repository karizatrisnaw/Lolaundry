package com.kelompok4.finalproject.model;

import com.kelompok4.finalproject.exception.PembayaranKurangException;
import com.kelompok4.finalproject.exception.StatusTidakValidException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Baris tabel pesanan. Id_Pesanan berformat PS001.
 * Rincian paket ada di list detailPesanan (tabel detail_pesanan).
 */
public class Pesanan {
    private String idPesanan;
    private Pelanggan pelanggan;
    private LocalDate tanggalPemesanan;
    private StatusPesanan statusPesanan = StatusPesanan.BELUM_DIPROSES;
    private String catatan;
    private long totalBiaya;
    private long potonganHarga;
    private long totalBayar;
    private StatusBayar statusBayar = StatusBayar.BELUM_DIBAYAR;
    private User user;

    private final List<DetailPesanan> detailPesanan = new ArrayList<>();

    /**
     * Metode pembayaran hanya untuk layar Pembayaran, bukan kolom dump.
     */
    private MetodePembayaran metodePembayaran;

    public Pesanan(String idPesanan, Pelanggan pelanggan, User user, LocalDate tanggalPemesanan) {
        this.idPesanan = idPesanan;
        this.pelanggan = pelanggan;
        this.user = user;
        this.tanggalPemesanan = tanggalPemesanan;
    }

    public void tambahDetail(DetailPesanan detail) {
        if (detail.getIdPesanan() == null) {
            detail.setIdPesanan(idPesanan);
        }
        detailPesanan.add(detail);
    }

    /**
     * Hitung ulang Total_Biaya, Potongan_Harga, dan Total_Bayar
     * dari detail + Discount level pelanggan.
     */
    public void hitungUlang() {
        long jumlah = 0;
        for (DetailPesanan d : detailPesanan) {
            jumlah += d.getTotalBiaya();
        }
        this.totalBiaya = jumlah;
        this.potonganHarga = Pelanggan.diskonDari(pelanggan, jumlah);
        this.totalBayar = jumlah - this.potonganHarga;
    }

    public String getEstimasiTeks() {
        java.util.LinkedHashSet<String> unik = new java.util.LinkedHashSet<>();
        for (DetailPesanan d : detailPesanan) {
            if (d.getPaket() != null) {
                unik.add(d.getPaket().getEstimasiTeks());
            }
        }
        return unik.isEmpty() ? "-" : String.join(", ", unik);
    }

    public String getIdPesanan() { return idPesanan; }

    /** Dipakai PesananDAO setelah insert: id final dibuat database di dalam transaksi. */
    public void setIdPesananDariDatabase(String idPesanan) {
        this.idPesanan = idPesanan;
        for (DetailPesanan d : detailPesanan) {
            d.setIdPesanan(idPesanan);
        }
    }
    public Pelanggan getPelanggan() { return pelanggan; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public LocalDate getTanggalPemesanan() { return tanggalPemesanan; }
    public void setTanggalPemesanan(LocalDate tanggalPemesanan) { this.tanggalPemesanan = tanggalPemesanan; }

    public StatusPesanan getStatusPesanan() { return statusPesanan; }

    /** Isi status dari dump/database (bukan transisi di UI). */
    public void setStatusPesanan(StatusPesanan statusPesanan) { this.statusPesanan = statusPesanan; }

    /**
     * Ubah status dari layar Detail Pesanan.
     * Hanya boleh maju satu tahap; kalau loncat atau mundur, lempar StatusTidakValidException.
     */
    public void ubahStatus(StatusPesanan statusBaru) throws StatusTidakValidException {
        if (statusBaru == null || statusPesanan == statusBaru) {
            return;
        }
        if (statusPesanan == null || !statusPesanan.bolehMajuKe(statusBaru)) {
            throw new StatusTidakValidException(
                "Status tidak boleh loncat dari "
                + (statusPesanan == null ? "-" : statusPesanan.getLabel())
                + " ke " + statusBaru.getLabel()
                + ". Status hanya boleh maju satu tahap: Belum Diproses -> Sedang Diproses -> Siap Diambil -> Selesai."
            );
        }
        this.statusPesanan = statusBaru;
    }

    /** Cek uang diterima sebelum menandai lunas. */
    public void validasiUangDiterima(long uang) throws PembayaranKurangException {
        if (uang < totalBayar) {
            throw new PembayaranKurangException();
        }
    }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public long getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(long totalBiaya) { this.totalBiaya = totalBiaya; }

    public long getPotonganHarga() { return potonganHarga; }
    public void setPotonganHarga(long potonganHarga) { this.potonganHarga = potonganHarga; }

    public long getTotalBayar() { return totalBayar; }
    public void setTotalBayar(long totalBayar) { this.totalBayar = totalBayar; }

    public StatusBayar getStatusBayar() { return statusBayar; }
    public void setStatusBayar(StatusBayar statusBayar) { this.statusBayar = statusBayar; }

    public List<DetailPesanan> getDetailPesanan() { return detailPesanan; }

    public MetodePembayaran getMetodePembayaran() { return metodePembayaran; }
    public void setMetodePembayaran(MetodePembayaran metodePembayaran) { this.metodePembayaran = metodePembayaran; }

    /** Alias UI supaya controller lama tetap pendek. */
    public String getId() { return idPesanan; }
    public LocalDate getTanggal() { return tanggalPemesanan; }
    public StatusPesanan getStatus() { return statusPesanan; }
    public void setStatus(StatusPesanan status) throws StatusTidakValidException { ubahStatus(status); }
    public User getPetugas() { return user; }
    public List<DetailPesanan> getItems() { return detailPesanan; }
    public void tambahItem(DetailPesanan detail) { tambahDetail(detail); }

    public long getSubtotal() { return totalBiaya; }
    public long getDiskon() { return potonganHarga; }

    public boolean isLunas() { return statusBayar == StatusBayar.SUDAH_DIBAYAR; }

    public void setLunas(boolean lunas) {
        this.statusBayar = lunas ? StatusBayar.SUDAH_DIBAYAR : StatusBayar.BELUM_DIBAYAR;
    }

    public MetodePembayaran getMetode() { return metodePembayaran; }
    public void setMetode(MetodePembayaran metode) { this.metodePembayaran = metode; }

    public String getStatusPembayaran() {
        return statusBayar == null ? "" : statusBayar.getLabel();
    }

    public String getIdPelanggan() { return pelanggan == null ? null : pelanggan.getIdPelanggan(); }
    public String getIdUser() { return user == null ? null : user.getIdUser(); }
}
