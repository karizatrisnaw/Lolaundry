package com.kelompok4.finalproject.util;

import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Kumpulan fungsi bantu untuk memformat angka dan tanggal. */
public final class Format {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TANGGAL_PENDEK = DateTimeFormatter.ofPattern("dd/MM/yy");
    private static final DateTimeFormatter TANGGAL_PANJANG = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", INDONESIA);

    private Format() { }

    /** Contoh: 45000 -> "Rp 45.000" */
    public static String rupiah(double nilai) {
        NumberFormat nf = NumberFormat.getIntegerInstance(INDONESIA);
        return "Rp " + nf.format(Math.round(nilai));
    }

    /** Contoh: 45000 -> "Rp. 45.000,00" (gaya tabel di desain) */
    public static String rupiahDesimal(double nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(INDONESIA);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "Rp. " + nf.format(nilai);
    }

    public static String tanggal(LocalDate tanggal) {
        return tanggal.format(TANGGAL);
    }

    /** Format pendek seperti di tabel Figma Dashboard Petugas / Daftar Pesanan: 21/10/26. */
    public static String tanggalPendek(LocalDate tanggal) {
        return tanggal.format(TANGGAL_PENDEK);
    }

    /** Contoh: "Sabtu, 12 Mei 2027" */
    public static String tanggalPanjang(LocalDate tanggal) {
        return tanggal.format(TANGGAL_PANJANG);
    }

    public static String angka(double nilai) {
        if (nilai == Math.floor(nilai)) {
            return String.valueOf((long) nilai);
        }
        return String.valueOf(nilai);
    }

    /** Mengubah teks seperti "45.000" atau "45000" menjadi angka. Kosong = 0. */
    public static double parseAngka(String teks) {
        String bersih = teks == null ? "" : teks.replaceAll("[^0-9]", "");
        return bersih.isEmpty() ? 0 : Double.parseDouble(bersih);
    }

    /** Membuat DatePicker menampilkan tanggal dengan format dd/MM/yyyy. */
    public static void pasangFormatTanggal(DatePicker picker) {
        picker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate tanggal) {
                return tanggal == null ? "" : tanggal.format(TANGGAL);
            }

            @Override
            public LocalDate fromString(String teks) {
                try {
                    return teks == null || teks.isBlank() ? null : LocalDate.parse(teks.trim(), TANGGAL);
                } catch (Exception e) {
                    return null;
                }
            }
        });
    }
}
