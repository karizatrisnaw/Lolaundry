package com.kelompok4.finalproject.exception;

public class PembayaranKurangException extends Exception {

    public PembayaranKurangException() {
        super("Uang bayar tidak boleh kurang dari total.");
    }

    public PembayaranKurangException(String pesan) {
        super(pesan);
    }
}
