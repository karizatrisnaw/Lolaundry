package com.kelompok4.finalproject.model;

/**
 * Status_Bayar di tabel pesanan.
 *
 * Perhatian: di dump MySQL nilainya tertulis 'Belum DIbayar' (huruf I kapital).
 * Tampilan di UI memakai ejaan yang benar: "Belum Dibayar".
 * Saat menulis ke database, pakai toDb() supaya cocok dengan enum MySQL.
 */
public enum StatusBayar {
    SUDAH_DIBAYAR("Sudah Dibayar"),
    BELUM_DIBAYAR("Belum Dibayar");

    private final String label;

    StatusBayar(String label) { this.label = label; }

    /** Teks untuk tampilan (ejaan benar). */
    public String getLabel() { return label; }

    /** Nilai yang ditulis ke kolom Status_Bayar (termasuk typo dump). */
    public String toDb() {
        return this == BELUM_DIBAYAR ? "Belum DIbayar" : "Sudah Dibayar";
    }

    public static StatusBayar fromDb(String nilai) {
        if (nilai == null) {
            return null;
        }
        String s = nilai.trim();
        if (s.equalsIgnoreCase("Sudah Dibayar")) {
            return SUDAH_DIBAYAR;
        }
        // Terima typo dump 'Belum DIbayar' maupun ejaan biasa 'Belum Dibayar'
        if (s.equalsIgnoreCase("Belum DIbayar") || s.equalsIgnoreCase("Belum Dibayar")) {
            return BELUM_DIBAYAR;
        }
        throw new IllegalArgumentException("Status_Bayar tidak dikenali: " + nilai);
    }

    @Override
    public String toString() { return label; }
}
