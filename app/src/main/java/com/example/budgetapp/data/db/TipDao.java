package com.example.budgetapp.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.budgetapp.data.model.TipEntity;

import java.util.List;

@Dao
public interface TipDao {

    @Insert
    void insertAll(List<TipEntity> tips);

    @Insert
    void insert(TipEntity tip);

    @Query("SELECT COUNT(*) FROM tips")
    int getCount();

    @Query("SELECT * FROM tips ORDER BY RANDOM() LIMIT 1")
    TipEntity getRandomTip();
}
