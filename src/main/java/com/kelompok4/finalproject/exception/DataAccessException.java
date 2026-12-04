package com.kelompok4.finalproject.exception;

public class DataAccessException extends RuntimeException {

    public DataAccessException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}