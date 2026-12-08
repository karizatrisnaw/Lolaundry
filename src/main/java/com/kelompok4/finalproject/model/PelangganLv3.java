package com.kelompok4.finalproject.model;

/**
 * Pelanggan Level 3. Mengimplementasi interface Discount (20% sesuai dump L003).
 */
public class PelangganLv3 extends Pelanggan implements Discount {

    public static final double PERSEN = 20;

    public PelangganLv3(String idPelanggan, String namaPelanggan, String noHpPelanggan,
                        Level level, long totalTransaksi) {
        super(idPelanggan, namaPelanggan, noHpPelanggan, level, totalTransaksi);
    }

    @Override
    public double getPersenDiskon() {
        return PERSEN;
    }

    @Override
    public long hitungDiskon(long total) {
        return total * 20 / 100;
    }
}
