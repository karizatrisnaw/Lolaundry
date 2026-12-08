package com.kelompok4.finalproject.model;

/**
 * Pelanggan Level 0. Tidak mengimplementasi interface Discount (diskon 0%).
 */
public class PelangganLv0 extends Pelanggan {

    public PelangganLv0(String idPelanggan, String namaPelanggan, String noHpPelanggan,
                        Level level, long totalTransaksi) {
        super(idPelanggan, namaPelanggan, noHpPelanggan, level, totalTransaksi);
    }
}
