package com.kelompok4.finalproject.exception;

/** Aturan bisnis 01: berat atau jumlah harus lebih dari 0. */
public class BeratTidakValidException extends Exception {

    public BeratTidakValidException() {
        super("Berat atau jumlah harus lebih dari 0.");
    }

    public BeratTidakValidException(String pesan) {
        super(pesan);
    }
}
