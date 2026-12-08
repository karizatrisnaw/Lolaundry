package com.kelompok4.finalproject.model;

/**
 * Status_Bayar di tabel pesanan.
 *
 * laundry.sql di zip ini sudah dibetulkan menjadi 'Belum Dibayar'.
 * Dump lama menulis 'Belum DIbayar' (huruf I kapital); fromDb() tetap menerima dua-duanya,
 * dan karena collation MySQL tidak membedakan huruf besar/kecil, toDb() juga aman untuk dump lama.
 */
public enum StatusBayar {
    SUDAH_DIBAYAR("Sudah Dibayar"),
    BELUM_DIBAYAR("Belum Dibayar");

    private final String label;

    StatusBayar(String label) { this.label = label; }

    /** Teks untuk tampilan (ejaan benar). */
    public String getLabel() { return label; }

    /** Nilai yang ditulis ke kolom Status_Bayar. */
    public String toDb() {
        return label;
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
