package com.kelompok4.finalproject.model;

/**
 * Kelas induk (abstract) untuk "orang" di aplikasi.
 * User (tabel users) dan Pelanggan (tabel pelanggan) mewarisi kelas ini.
 * Nama kolom di database berbeda, jadi turunan menyimpan field skemanya sendiri
 * dan getId/getNama/getNoHp hanya merapikan akses di UI.
 */
public abstract class Orang {

    protected Orang() { }

    public abstract String getId();
    public abstract String getNama();
    public abstract String getNoHp();

    /** Setiap turunan menjelaskan perannya (contoh polymorphism). */
    public abstract String getPeran();

    @Override
    public String toString() {
        return getId() + " - " + getNama();
    }
}
