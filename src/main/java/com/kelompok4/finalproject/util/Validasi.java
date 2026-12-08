package com.kelompok4.finalproject.util;

/**
 * Cek isian form. Setiap method mengembalikan pesan error, atau null kalau isian benar.
 * Controller cukup: String err = Validasi.wajib(...); if (err != null) { tampilkan; return; }
 */
public final class Validasi {

    private Validasi() { }

    public static String wajib(String isi, String namaKolom) {
        return isi == null || isi.isBlank() ? namaKolom + " wajib diisi." : null;
    }

    /** Nomor HP Indonesia: diawali 08, total 10–14 digit angka. */
    public static String noHp(String isi) {
        String err = wajib(isi, "No. HP");
        if (err != null) {
            return err;
        }
        return isi.trim().matches("08\\d{8,12}") ? null : "No. HP harus angka, diawali 08, 10-14 digit.";
    }

    public static String email(String isi) {
        String err = wajib(isi, "Email");
        if (err != null) {
            return err;
        }
        return isi.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+") ? null : "Format email tidak valid.";
    }

    /** Angka bulat lebih dari 0 (harga, estimasi, berat). */
    public static String angkaPositif(String isi, String namaKolom) {
        String err = wajib(isi, namaKolom);
        if (err != null) {
            return err;
        }
        String bersih = isi.trim().replace(".", "").replace(",", "");
        if (!bersih.matches("\\d+")) {
            return namaKolom + " harus berupa angka.";
        }
        return Long.parseLong(bersih) > 0 ? null : namaKolom + " harus lebih dari 0.";
    }

    /** Username tanpa spasi, 3–30 huruf/angka/titik/underscore, boleh diawali @. */
    public static String username(String isi) {
        String err = wajib(isi, "Username");
        if (err != null) {
            return err;
        }
        return isi.trim().matches("@?[A-Za-z0-9._]{3,30}") ? null
            : "Username 3-30 karakter, hanya huruf, angka, titik, atau underscore (tanpa spasi).";
    }

    public static String password(String isi) {
        String err = wajib(isi, "Password");
        if (err != null) {
            return err;
        }
        return isi.length() >= 2 ? null : "Password minimal 2 karakter.";
    }
}
