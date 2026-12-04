package com.kelompok4.finalproject;

import com.kelompok4.finalproject.dao.LevelDAO;
import com.kelompok4.finalproject.model.Level;

public class TesLevel {
    public static void main(String[] args){
        for(Level l : new LevelDAO().getAll()){
            System.out.println(l.getIdLevel() + "|" + l.getNamaLevel() + "|" + l.getDiscount() + "%");
        }
    }
    
}
