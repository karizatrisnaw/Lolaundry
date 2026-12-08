package com.kelompok4.finalproject.model;

/**
 * Interface DISCOUNT dari slide Hierarki Pelanggan.
 * Hanya diimplementasi oleh PelangganLv1, PelangganLv2, dan PelangganLv3.
 * PelangganLv0 tidak mengimplementasi interface ini (tidak dapat diskon).
 */
public interface Discount {

    /** Persen diskon (10, 15, atau 20 sesuai dump level). */
    double getPersenDiskon();

    /** Potongan rupiah dari total biaya, dihitung dari persen di atas. */
    long hitungDiskon(long total);
}
