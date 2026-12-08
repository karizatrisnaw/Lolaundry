package com.kelompok4.finalproject.model;

/**
 * Pelanggan Level 2. Mengimplementasi interface Discount (15% sesuai dump L002).
 */
public class PelangganLv2 extends Pelanggan implements Discount {

    public static final double PERSEN = 15;

    public PelangganLv2(String idPelanggan, String namaPelanggan, String noHpPelanggan,
                        Level level, long totalTransaksi) {
        super(idPelanggan, namaPelanggan, noHpPelanggan, level, totalTransaksi);
    }

    @Override
    public double getPersenDiskon() {
        return PERSEN;
    }

    @Override
    public long hitungDiskon(long total) {
        return total * 15 / 100;
    }
}
