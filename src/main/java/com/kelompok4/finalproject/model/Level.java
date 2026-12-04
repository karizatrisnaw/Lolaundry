package com.kelompok4.finalproject.model;

/**
 * Baris tabel level (Id_Level L000–L003).
 * Discount adalah persen (0, 10, 15, 20). MinTransaksi adalah ambang rupiah.
 */
public class Level {
    private String idLevel;
    private String namaLevel;
    private int discount;
    private long minTransaksi;

    public Level(String idLevel, String namaLevel, int discount, long minTransaksi) {
        this.idLevel = idLevel;
        this.namaLevel = namaLevel;
        this.discount = discount;
        this.minTransaksi = minTransaksi;
    }

    public String getIdLevel() { return idLevel; }
    public void setIdLevel(String idLevel) { this.idLevel = idLevel; }

    public String getNamaLevel() { return namaLevel; }
    public void setNamaLevel(String namaLevel) { this.namaLevel = namaLevel; }

    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }

    public long getMinTransaksi() { return minTransaksi; }
    public void setMinTransaksi(long minTransaksi) { this.minTransaksi = minTransaksi; }

    /** Angka level dari Id_Level, contoh L003 -> 3. Dipakai teks "lvl 3" di UI. */
    public int getNomor() {
        String angka = idLevel == null ? "" : idLevel.replaceAll("[^0-9]", "");
        return angka.isEmpty() ? 0 : Integer.parseInt(angka);
    }

    @Override
    public String toString() {
        return namaLevel;
    }
}
