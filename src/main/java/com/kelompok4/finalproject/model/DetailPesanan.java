package com.kelompok4.finalproject.model;

import com.kelompok4.finalproject.exception.BeratTidakValidException;

/**
 * Baris tabel detail_pesanan (satu item paket dalam sebuah pesanan).
 * Id_Detail berformat DT001. Berat_Pesanan adalah int. Harga_Detail adalah
 * harga per kg pada saat pesanan dibuat (bisa berbeda dari harga paket sekarang).
 */
public class DetailPesanan {
    private String idDetail;
    private String idPesanan;
    private Paket paket;
    private long hargaDetail;
    private long totalBiaya;
    private int beratPesanan;

    public DetailPesanan(String idDetail, String idPesanan, Paket paket,
                         long hargaDetail, long totalBiaya, int beratPesanan)
            throws BeratTidakValidException {
        this.idDetail = idDetail;
        this.idPesanan = idPesanan;
        this.paket = paket;
        this.hargaDetail = hargaDetail;
        this.totalBiaya = totalBiaya;
        this.beratPesanan = wajibPositif(beratPesanan);
    }

    /** Item baru: Harga_Detail diambil dari paket, Total_Biaya = harga × berat. */
    public DetailPesanan(String idDetail, String idPesanan, Paket paket, int beratPesanan)
            throws BeratTidakValidException {
        this(idDetail, idPesanan, paket,
            paket.getHargaPaket(),
            paket.getHargaPaket() * (long) wajibPositif(beratPesanan),
            beratPesanan);
    }

    private static int wajibPositif(int berat) throws BeratTidakValidException {
        if (berat <= 0) {
            throw new BeratTidakValidException();
        }
        return berat;
    }

    public String getIdDetail() { return idDetail; }
    public void setIdDetail(String idDetail) { this.idDetail = idDetail; }

    public String getIdPesanan() { return idPesanan; }
    public void setIdPesanan(String idPesanan) { this.idPesanan = idPesanan; }

    public Paket getPaket() { return paket; }
    public void setPaket(Paket paket) { this.paket = paket; }

    public String getIdPaket() { return paket == null ? null : paket.getIdPaket(); }

    public long getHargaDetail() { return hargaDetail; }
    public void setHargaDetail(long hargaDetail) { this.hargaDetail = hargaDetail; }

    public long getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(long totalBiaya) { this.totalBiaya = totalBiaya; }

    public int getBeratPesanan() { return beratPesanan; }
    public void setBeratPesanan(int beratPesanan) throws BeratTidakValidException {
        this.beratPesanan = wajibPositif(beratPesanan);
    }

    /** Alias UI. */
    public int getBerat() { return beratPesanan; }
    public long getSubtotal() { return totalBiaya; }
}
