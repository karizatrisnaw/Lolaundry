package com.kelompok4.finalproject.model;

/**
 * Kelas induk PELANGGAN (slide Hierarki Pelanggan).
 * Pelanggan bukan user: tidak login, hanya data master + level.
 * Turunannya: PelangganLv0, PelangganLv1, PelangganLv2, PelangganLv3.
 * Buat objek lewat factory buat(...), jangan mengetik new PelangganLvX di controller.
 */
public abstract class Pelanggan {

    private String idPelanggan;
    private String namaPelanggan;
    private String noHpPelanggan;
    private Level level;
    private long totalTransaksi;

    protected Pelanggan(String idPelanggan, String namaPelanggan, String noHpPelanggan,
                        Level level, long totalTransaksi) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noHpPelanggan = noHpPelanggan;
        this.level = level;
        this.totalTransaksi = totalTransaksi;
    }

    /**
     * Factory: pilih subclass yang tepat menurut Id_Level (L000–L003).
     * Dipakai PelangganDAO saat membaca baris pelanggan JOIN level.
     * Parameter level boleh null; kalau null, dibuatkan Level tampilan dari id-nya.
     */
    public static Pelanggan buat(String idLevel, String idPelanggan, String namaPelanggan,
                                 String noHpPelanggan, long totalTransaksi) {
        return buat(idLevel, idPelanggan, namaPelanggan, noHpPelanggan, totalTransaksi, null);
    }

    public static Pelanggan buat(String idLevel, String idPelanggan, String namaPelanggan,
                                 String noHpPelanggan, long totalTransaksi, Level level) {
        String kode = normalisasiIdLevel(idLevel);
        Level tampilan = level != null ? level : Level.untukTampilan(kode);
        return switch (kode) {
            case "L001" -> new PelangganLv1(idPelanggan, namaPelanggan, noHpPelanggan, tampilan, totalTransaksi);
            case "L002" -> new PelangganLv2(idPelanggan, namaPelanggan, noHpPelanggan, tampilan, totalTransaksi);
            case "L003" -> new PelangganLv3(idPelanggan, namaPelanggan, noHpPelanggan, tampilan, totalTransaksi);
            default -> new PelangganLv0(idPelanggan, namaPelanggan, noHpPelanggan, tampilan, totalTransaksi);
        };
    }

    /** L001, l001, atau 1 dianggap L001. Kosong atau tidak dikenali menjadi L000. */
    public static String normalisasiIdLevel(String idLevel) {
        if (idLevel == null) {
            return "L000";
        }
        String s = idLevel.trim().toUpperCase();
        if (s.matches("L00[0-3]")) {
            return s;
        }
        String angka = s.replaceAll("[^0-9]", "");
        if ("0".equals(angka) || "1".equals(angka) || "2".equals(angka) || "3".equals(angka)) {
            return "L00" + angka;
        }
        return "L000";
    }

    /**
     * Hitung potongan lewat interface Discount.
     * Lv0 tidak mengimplementasi Discount, jadi hasilnya 0.
     */
    public static long diskonDari(Pelanggan pelanggan, long total) {
        if (pelanggan instanceof Discount diskon) {
            return diskon.hitungDiskon(total);
        }
        return 0;
    }

    /** Persen diskon (0 untuk Lv0 atau null). */
    public static double persenDiskonDari(Pelanggan pelanggan) {
        if (pelanggan instanceof Discount diskon) {
            return diskon.getPersenDiskon();
        }
        return 0;
    }

    public String getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(String idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNoHpPelanggan() { return noHpPelanggan; }
    public void setNoHpPelanggan(String noHpPelanggan) { this.noHpPelanggan = noHpPelanggan; }

    /** Level untuk tampilan (nama, nomor). Perhitungan diskon tidak lewat sini. */
    public Level getLevel() { return level; }

    public String getIdLevel() { return level == null ? null : level.getIdLevel(); }

    public long getTotalTransaksi() { return totalTransaksi; }
    public void setTotalTransaksi(long totalTransaksi) { this.totalTransaksi = totalTransaksi; }

    public void tambahTransaksi(double jumlah) {
        this.totalTransaksi += Math.round(jumlah);
    }

    public String getId() { return idPelanggan; }
    public String getNama() { return namaPelanggan; }
    public String getNoHp() { return noHpPelanggan; }

    public void setNama(String nama) { this.namaPelanggan = nama; }
    public void setNoHp(String noHp) { this.noHpPelanggan = noHp; }

    /** Nomor level untuk teks UI "lvl 1" / "Level 1". */
    public int getNomorLevel() {
        return level == null ? 0 : level.getNomor();
    }

    @Override
    public String toString() {
        return getId() + " - " + getNama();
    }
}
