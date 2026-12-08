package com.kelompok4.finalproject;

import java.sql.SQLException;

import com.kelompok4.finalproject.dao.LevelDAO;
import com.kelompok4.finalproject.model.Level;

public class TesLevel {
    public static void main(String[] args) throws SQLException {
        LevelDAO dao = new LevelDAO();

        // Tes 1: getAll
        System.out.println("=== getAll ===");
        for (Level level : dao.getAll()) {
            System.out.println(level.getIdLevel() + " | " + level.getNamaLevel()
                    + " | " + level.getDiscount() + "% | min " + level.getMinTransaksi());
        }

        // Tes 2: getById, id yang ada
        System.out.println("=== getById L001 ===");
        Level l = dao.getById("L001");
        System.out.println(l == null ? "tidak ditemukan" : l.getNamaLevel());

        // Tes 3: getById, id yang tidak ada
        System.out.println("=== getById L999 ===");
        System.out.println(dao.getById("L999") == null ? "tidak ditemukan" : "SALAH, harusnya null");
    }
}