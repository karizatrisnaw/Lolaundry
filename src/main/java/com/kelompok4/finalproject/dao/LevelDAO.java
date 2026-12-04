package com.kelompok4.finalproject.dao;

import com.kelompok4.finalproject.model.Level;
import com.kelompok4.finalproject.exception.DataAccessException;
import com.kelompok4.finalproject.util.Koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LevelDAO {

    public List<Level> getAll() {
        List<Level> hasil = new ArrayList<>();
        String sql = "SELECT * FROM level";

        try(Connection c = Koneksi.getConnection();
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    String idLevel = rs.getString("Id_Level");
                    String nama = rs.getString("NamaLevel");
                    int diskon = rs.getInt("Discount");
                    long min = rs.getLong("MinTransaksi");

                    hasil.add(new Level(idLevel, nama, diskon, min));
                }
            }catch(SQLException e){
                throw new DataAccessException("Gagal mengambil data level", e);
            }

            return hasil;
        }
    }  