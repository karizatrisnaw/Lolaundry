package com.kelompok4.finalproject.exception;

/** Aturan bisnis 03: status hanya boleh maju satu tahap, tidak boleh loncat. */
public class StatusTidakValidException extends Exception {

    public StatusTidakValidException() {
        super("Status tidak boleh loncat. Status hanya boleh maju satu tahap: "
            + "Belum Diproses -> Sedang Diproses -> Siap Diambil -> Selesai.");
    }

    public StatusTidakValidException(String pesan) {
        super(pesan);
    }
}
