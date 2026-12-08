package com.kelompok4.finalproject.model;

/** Status_Pesanan di tabel pesanan. */
public enum StatusPesanan {
    BELUM_DIPROSES("Belum Diproses"),
    SEDANG_DIPROSES("Sedang Diproses"),
    SIAP_DIAMBIL("Siap Diambil"),
    SELESAI("Selesai");

    private final String label;

    StatusPesanan(String label) { this.label = label; }

    public String getLabel() { return label; }

    public String toDb() { return label; }

    public static StatusPesanan fromDb(String nilai) {
        if (nilai == null) {
            return null;
        }
        String s = nilai.trim();
        for (StatusPesanan st : values()) {
            if (st.label.equalsIgnoreCase(s)) {
                return st;
            }
        }
        throw new IllegalArgumentException("Status_Pesanan tidak dikenali: " + nilai);
    }

    /**
     * Status hanya boleh tetap di tempat, atau maju tepat satu tahap:
     * Belum Diproses -> Sedang Diproses -> Siap Diambil -> Selesai.
     */
    public boolean bolehMajuKe(StatusPesanan tujuan) {
        if (tujuan == null) {
            return false;
        }
        return tujuan == this || tujuan.ordinal() == this.ordinal() + 1;
    }

    @Override
    public String toString() { return label; }
}

