package com.kelompok4.finalproject.model;

public class Paket {
    private String idPaket;
    private String namaPaket;
    private long hargaPaket;
    private int estimasiPengerjaan;

    public Paket(String idPaket, String namaPaket, long hargaPaket, int estimasiPengerjaan) {
        this.idPaket = idPaket;
        this.namaPaket = namaPaket;
        this.hargaPaket = hargaPaket;
        this.estimasiPengerjaan = estimasiPengerjaan;
    }

    public String getIdPaket() { return idPaket; }
    public void setIdPaket(String idPaket) { this.idPaket = idPaket; }

    public String getNamaPaket() { return namaPaket; }
    public void setNamaPaket(String namaPaket) { this.namaPaket = namaPaket; }

    public long getHargaPaket() { return hargaPaket; }
    public void setHargaPaket(long hargaPaket) { this.hargaPaket = hargaPaket; }

    public int getEstimasiPengerjaan() { return estimasiPengerjaan; }
    public void setEstimasiPengerjaan(int estimasiPengerjaan) { this.estimasiPengerjaan = estimasiPengerjaan; }

    public String getId() { return idPaket; }
    public String getNama() { return namaPaket; }
    public void setNama(String nama) { this.namaPaket = nama; }

    public String getEstimasiTeks() {
        return estimasiPengerjaan + " Hari";
    }

    public void setEstimasiDariTeks(String teks) {
        this.estimasiPengerjaan = parseEstimasi(teks);
    }

    public static int parseEstimasi(String teks) {
        String angka = teks == null ? "" : teks.trim().replaceAll("[^0-9]", "");
        return angka.isEmpty() ? 0 : Integer.parseInt(angka);
    }

    @Override
    public String toString() {
        return namaPaket;
    }
}
