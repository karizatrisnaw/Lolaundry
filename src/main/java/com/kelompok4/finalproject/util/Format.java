package com.kelompok4.finalproject.util;

import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Format {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TANGGAL_PENDEK = DateTimeFormatter.ofPattern("dd/MM/yy");
    private static final DateTimeFormatter TANGGAL_PANJANG = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", INDONESIA);

    private Format() { }

    public static String rupiah(long nilai) {
        NumberFormat nf = NumberFormat.getIntegerInstance(INDONESIA);
        return "Rp " + nf.format(nilai);
    }

    public static String rupiahDesimal(long nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(INDONESIA);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "Rp. " + nf.format(nilai);
    }

    public static String tanggal(LocalDate tanggal) {
        return tanggal.format(TANGGAL);
    }

    public static String tanggalPendek(LocalDate tanggal) {
        return tanggal.format(TANGGAL_PENDEK);
    }

    public static String tanggalPanjang(LocalDate tanggal) {
        return tanggal.format(TANGGAL_PANJANG);
    }

    public static String angka(long nilai) {
        return String.valueOf(nilai);
    }

    public static long parseAngka(String teks) {
        String bersih = teks == null ? "" : teks.replaceAll("[^0-9]", "");
        return bersih.isEmpty() ? 0 : Long.parseLong(bersih);
    }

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
