package com.kelompok4.finalproject.data;

import com.kelompok4.finalproject.model.DetailPesanan;
import com.kelompok4.finalproject.model.Level;
import com.kelompok4.finalproject.model.Paket;
import com.kelompok4.finalproject.model.Pelanggan;
import com.kelompok4.finalproject.model.Pesanan;
import com.kelompok4.finalproject.model.RoleUser;
import com.kelompok4.finalproject.model.StatusBayar;
import com.kelompok4.finalproject.model.StatusPesanan;
import com.kelompok4.finalproject.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.List;

/**
 * Data contoh di memori, disalin dari dump MySQL database `laundry`.
 * Dipakai selama DAO belum diisi (lihat PANDUAN-DATABASE.md).
 * Setiap kali aplikasi dijalankan ulang, data kembali seperti dump.
 */
public class DataStore {
    private static DataStore instance;

    private final ObservableList<Level> levelList = FXCollections.observableArrayList();
    private final ObservableList<User> userList = FXCollections.observableArrayList();
    private final ObservableList<Paket> paketList = FXCollections.observableArrayList();
    private final ObservableList<Pelanggan> pelangganList = FXCollections.observableArrayList();
    private final ObservableList<Pesanan> pesananList = FXCollections.observableArrayList();
    private final ObservableList<DetailPesanan> detailPesananList = FXCollections.observableArrayList();

    private DataStore() {
        isiDariDump();
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public ObservableList<Level> getLevelList() { return levelList; }
    public ObservableList<User> getUserList() { return userList; }
    public ObservableList<Paket> getPaketList() { return paketList; }
    public ObservableList<Pelanggan> getPelangganList() { return pelangganList; }
    public ObservableList<Pesanan> getPesananList() { return pesananList; }
    public ObservableList<DetailPesanan> getDetailPesananList() { return detailPesananList; }

    /** Petugas saja (Role_User = Petugas), untuk tabel Kelola Petugas. */
    public List<User> getPetugasList() {
        return userList.stream().filter(u -> u.getRoleUser() == RoleUser.PETUGAS).toList();
    }

    public Level cariLevel(String idLevel) {
        for (Level l : levelList) {
            if (l.getIdLevel().equalsIgnoreCase(idLevel)) {
                return l;
            }
        }
        return null;
    }

    public User cariUser(String idUser) {
        for (User u : userList) {
            if (u.getIdUser().equalsIgnoreCase(idUser)) {
                return u;
            }
        }
        return null;
    }

    public Paket cariPaket(String idPaket) {
        for (Paket p : paketList) {
            if (p.getIdPaket().equalsIgnoreCase(idPaket)) {
                return p;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- login (tabel users)

    /** Cocokkan Username + Password_User. Username boleh diketik dengan atau tanpa @. */
    public User login(String username, String password) {
        for (User u : userList) {
            if (u.cocok(username, password)) {
                return u;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- pencarian

    public Pelanggan cariPelanggan(String kataKunci) {
        String k = kataKunci.trim().toLowerCase();
        String kUser = User.normalisasi(k);
        for (Pelanggan p : pelangganList) {
            if (p.getId().equalsIgnoreCase(k)
                || p.getId().equalsIgnoreCase(kUser)
                || p.getNama().toLowerCase().contains(k)) {
                return p;
            }
        }
        return null;
    }

    public Pesanan cariPesanan(String id) {
        String kunci = id == null ? "" : id.trim();
        for (Pesanan p : pesananList) {
            if (p.getId().equalsIgnoreCase(kunci)) {
                return p;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- ID otomatis (format dump)

    public String idPelangganBaru() {
        return buatId("LA", 3, pelangganList.stream().map(Pelanggan::getIdPelanggan).toList());
    }

    public String idPaketBaru() {
        return buatId("PA", 3, paketList.stream().map(Paket::getIdPaket).toList());
    }

    public String idPesananBaru() {
        return buatId("PS", 3, pesananList.stream().map(Pesanan::getIdPesanan).toList());
    }

    public String idDetailBaru() {
        return buatId("DT", 3, detailPesananList.stream().map(DetailPesanan::getIdDetail).toList());
    }

    public String idPetugasBaru() {
        return buatId("P", 3, userList.stream()
            .filter(u -> u.getRoleUser() == RoleUser.PETUGAS)
            .map(User::getIdUser).toList());
    }

    private String buatId(String awalan, int digit, List<String> sudahAda) {
        int n = 1;
        while (true) {
            String id = awalan + String.format("%0" + digit + "d", n++);
            boolean dipakai = false;
            for (String s : sudahAda) {
                if (s != null && s.equalsIgnoreCase(id)) {
                    dipakai = true;
                    break;
                }
            }
            if (!dipakai) {
                return id;
            }
        }
    }

    // ---------------------------------------------------------------- data dump laundry.sql

    private void isiDariDump() {
        levelList.addAll(
            new Level("L000", "Level 0", 0, 0),
            new Level("L001", "Level 1", 10, 250_000),
            new Level("L002", "Level 2", 15, 500_000),
            new Level("L003", "Level 3", 20, 750_000)
        );

        // Tabel users: admin A001, petugas P001–P007 (username di dump diawali @)
        userList.addAll(
            new User("A001", "@adminlola", RoleUser.ADMIN, "08120000001", "Putu Admin Utama", "admin123", "admin@lolaundry.com"),
            new User("P001", "@onykarin", RoleUser.PETUGAS, "08133333111", "Nyoman Karina", "k1", "kar@gmail.com"),
            new User("P002", "@jjhyun", RoleUser.PETUGAS, "08266666222", "Nengah Jaehyun", "j1", "jae@gmail.com"),
            new User("P003", "@lalalisa", RoleUser.PETUGAS, "08377777333", "Komang Lisa", "l1", "lis@gmail.com"),
            new User("P004", "@tinmartin", RoleUser.PETUGAS, "08677777444", "Ketut Martin", "t1", "mar@gmail.com"),
            new User("P005", "@eyvernon", RoleUser.PETUGAS, "08700000555", "Putu Vernon", "v1", "ver@gmail.com"),
            new User("P006", "@everykai", RoleUser.PETUGAS, "08955555666", "Made Kai", "i1", "kai@gmail.com"),
            new User("P007", "@sanajn", RoleUser.PETUGAS, "08511111111", "Ayu Sana Anjani", "s1", "san@gmail.com")
        );

        paketList.addAll(
            new Paket("PA001", "Cuci Kering", 5000, 2),
            new Paket("PA002", "Cuci Setrika", 7000, 3),
            new Paket("PA003", "Setrika Saja", 4000, 1),
            new Paket("PA004", "Cuci Express (1 Hari)", 10000, 1),
            new Paket("PA005", "Cuci Bedcover / Selimut", 15000, 3)
        );

        pelangganList.addAll(
            new Pelanggan("LA001", "Putu Winwin", "08111111111", cariLevel("L001"), 250_000),
            new Pelanggan("LA002", "Kadek Tenlee", "08222222222", cariLevel("L002"), 500_000),
            new Pelanggan("LA003", "Komang Beomgyu", "08333333333", cariLevel("L003"), 750_000),
            new Pelanggan("LA004", "Made Winter", "08444444444", cariLevel("L000"), 45_000),
            new Pelanggan("LA005", "Nyoman Mingyu", "08566666666", cariLevel("L001"), 310_000),
            new Pelanggan("LA006", "Ketut Chaewon", "08788888888", cariLevel("L002"), 480_000),
            new Pelanggan("LA007", "Wayan Jeonghan", "08555555555", cariLevel("L000"), 75_000)
        );

        // Pesanan + detail: nilai Total_Biaya / Potongan_Harga / Total_Bayar disalin apa adanya dari dump
        tambahPesananDump("PS001", "LA007", LocalDate.of(2026, 10, 21), StatusPesanan.SEDANG_DIPROSES,
            "Pisahkan baju putih", 45_000, 0, 45_000, StatusBayar.BELUM_DIBAYAR, "P001",
            d("DT001", "PA001", 5000, 25_000, 5),
            d("DT002", "PA003", 4000, 20_000, 5));
        tambahPesananDump("PS002", "LA001", LocalDate.of(2026, 10, 22), StatusPesanan.SELESAI,
            "Pewangi vanilla", 60_000, 6_000, 54_000, StatusBayar.SUDAH_DIBAYAR, "P002",
            d("DT003", "PA004", 10000, 60_000, 6));
        tambahPesananDump("PS003", "LA002", LocalDate.of(2026, 10, 23), StatusPesanan.SIAP_DIAMBIL,
            "Lipat rapi", 100_000, 15_000, 85_000, StatusBayar.SUDAH_DIBAYAR, "P003",
            d("DT004", "PA002", 7000, 70_000, 10),
            d("DT005", "PA005", 15000, 30_000, 2));
        tambahPesananDump("PS004", "LA003", LocalDate.of(2026, 10, 24), StatusPesanan.SEDANG_DIPROSES,
            "Jangan disetrika suhu tinggi", 80_000, 16_000, 64_000, StatusBayar.BELUM_DIBAYAR, "P001",
            d("DT006", "PA004", 10000, 80_000, 8));
        tambahPesananDump("PS005", "LA004", LocalDate.of(2026, 10, 25), StatusPesanan.BELUM_DIPROSES,
            "-", 25_000, 0, 25_000, StatusBayar.BELUM_DIBAYAR, "P007",
            d("DT007", "PA001", 5000, 25_000, 5));
        tambahPesananDump("PS006", "LA005", LocalDate.of(2026, 10, 25), StatusPesanan.SELESAI,
            "Bedcover minta diplastik", 70_000, 7_000, 63_000, StatusBayar.SUDAH_DIBAYAR, "P004",
            d("DT008", "PA002", 7000, 70_000, 10));
        tambahPesananDump("PS007", "LA006", LocalDate.of(2026, 10, 26), StatusPesanan.SIAP_DIAMBIL,
            "-", 50_000, 7_500, 42_500, StatusBayar.BELUM_DIBAYAR, "P002",
            d("DT009", "PA001", 5000, 50_000, 10));
    }

    private record CalonDetail(String idDetail, String idPaket, long harga, long total, int berat) { }

    private CalonDetail d(String idDetail, String idPaket, long harga, long total, int berat) {
        return new CalonDetail(idDetail, idPaket, harga, total, berat);
    }

    private void tambahPesananDump(String id, String idPelanggan, LocalDate tanggal, StatusPesanan status,
                                   String catatan, long totalBiaya, long potongan, long totalBayar,
                                   StatusBayar statusBayar, String idUser, CalonDetail... detail) {
        Pesanan pesanan = new Pesanan(id, pelanggan(idPelanggan), cariUser(idUser), tanggal);
        pesanan.setStatusPesanan(status);
        pesanan.setCatatan(catatan);
        pesanan.setTotalBiaya(totalBiaya);
        pesanan.setPotonganHarga(potongan);
        pesanan.setTotalBayar(totalBayar);
        pesanan.setStatusBayar(statusBayar);
        for (CalonDetail c : detail) {
            DetailPesanan baris = new DetailPesanan(c.idDetail, id, cariPaket(c.idPaket), c.harga, c.total, c.berat);
            pesanan.tambahDetail(baris);
            detailPesananList.add(baris);
        }
        pesananList.add(pesanan);
    }

    private Pelanggan pelanggan(String id) {
        for (Pelanggan p : pelangganList) {
            if (p.getIdPelanggan().equals(id)) {
                return p;
            }
        }
        throw new IllegalStateException("Pelanggan dump tidak ketemu: " + id);
    }
}
