package com.kelompok4.finalproject.model;

/** Baris tabel pelanggan. Id_Level merujuk ke tabel level. */
public class Pelanggan extends Orang {
    private String idPelanggan;
    private String namaPelanggan;
    private String noHpPelanggan;
    private Level level;
    private long totalTransaksi;

    public Pelanggan(String idPelanggan, String namaPelanggan, String noHpPelanggan,
                     Level level, long totalTransaksi) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noHpPelanggan = noHpPelanggan;
        this.level = level;
        this.totalTransaksi = totalTransaksi;
    }

    public String getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(String idPelanggan) { this.idPelanggan = idPelanggan; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNoHpPelanggan() { return noHpPelanggan; }
    public void setNoHpPelanggan(String noHpPelanggan) { this.noHpPelanggan = noHpPelanggan; }

    public Level getLevel() { return level; }
    public void setLevel(Level level) { this.level = level; }

    public String getIdLevel() { return level == null ? null : level.getIdLevel(); }

    public long getTotalTransaksi() { return totalTransaksi; }
    public void setTotalTransaksi(long totalTransaksi) { this.totalTransaksi = totalTransaksi; }

    public void tambahTransaksi(double jumlah) {
        this.totalTransaksi += Math.round(jumlah);
    }

    @Override public String getId() { return idPelanggan; }
    @Override public String getNama() { return namaPelanggan; }
    @Override public String getNoHp() { return noHpPelanggan; }

    public void setNama(String nama) { this.namaPelanggan = nama; }
    public void setNoHp(String noHp) { this.noHpPelanggan = noHp; }

    /** Nomor level untuk teks UI "lvl 1" / "Level 1". */
    public int getNomorLevel() {
        return level == null ? 0 : level.getNomor();
    }

    @Override
    public String getPeran() {
        return "Pelanggan";
    }
}
