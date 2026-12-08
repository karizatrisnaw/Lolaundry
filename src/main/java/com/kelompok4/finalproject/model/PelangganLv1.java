package com.kelompok4.finalproject.model;

/**
 * Pelanggan Level 1. Mengimplementasi interface Discount (10% sesuai dump L001).
 */
public class PelangganLv1 extends Pelanggan implements Discount {

    public static final double PERSEN = 10;

    public PelangganLv1(String idPelanggan, String namaPelanggan, String noHpPelanggan,
                        Level level, long totalTransaksi) {
        super(idPelanggan, namaPelanggan, noHpPelanggan, level, totalTransaksi);
    }

    @Override
    public double getPersenDiskon() {
        return PERSEN;
    }

    @Override
    public long hitungDiskon(long total) {
        return total * 10 / 100;
    }
}
