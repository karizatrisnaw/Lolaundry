package com.kelompok4.finalproject.model;

/**
 * Pilihan metode di layar Pembayaran (Tunai / Transfer).
 * Kolom ini TIDAK ada di dump tabel pesanan; hanya dipakai di UI.
 * Jangan disimpan lewat DAO sampai skemanya ditambah.
 */
public enum MetodePembayaran {
    TUNAI("Tunai"),
    TRANSFER("Transfer");

    private final String label;

    MetodePembayaran(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
