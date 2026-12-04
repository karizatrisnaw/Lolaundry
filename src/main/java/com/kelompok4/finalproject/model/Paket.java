package com.kelompok4.finalproject.model;

/**
 * Baris tabel paket.
 * Id_Paket berformat PA001. Estimasi_Pengerjaan di dump adalah int (hari),
 * tanpa satuan jam/hari terpisah.
 */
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

    /** Alias UI. */
    public String getId() { return idPaket; }
    public String getNama() { return namaPaket; }
    public void setNama(String nama) { this.namaPaket = nama; }

    /** Teks tabel/form: "2 Hari". Dump hanya menyimpan angkanya. */
    public String getEstimasiTeks() {
        return estimasiPengerjaan + " Hari";
    }

    /**
     * Membaca isian form seperti "2", "2 Hari", atau "3 hari".
     * Angka saja dianggap hari.
     */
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
