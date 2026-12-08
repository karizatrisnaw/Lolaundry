package com.kelompok4.finalproject.exception;

/** Aturan bisnis 02: uang bayar tidak boleh kurang dari total. */
public class PembayaranKurangException extends Exception {

    public PembayaranKurangException() {
        super("Uang bayar tidak boleh kurang dari total.");
    }

    public PembayaranKurangException(String pesan) {
        super(pesan);
    }
}
