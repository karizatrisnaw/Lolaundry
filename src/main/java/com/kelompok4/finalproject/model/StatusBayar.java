package com.kelompok4.finalproject.model;

public enum StatusBayar {
    SUDAH_DIBAYAR("Sudah Dibayar"),
    BELUM_DIBAYAR("Belum Dibayar");

    private final String label;

    StatusBayar(String label) { this.label = label; }

    public String getLabel() { return label; }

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
        if (s.equalsIgnoreCase("Belum DIbayar") || s.equalsIgnoreCase("Belum Dibayar")) {
            return BELUM_DIBAYAR;
        }
        throw new IllegalArgumentException("Status_Bayar tidak dikenali: " + nilai);
    }

    @Override
    public String toString() { return label; }
}
