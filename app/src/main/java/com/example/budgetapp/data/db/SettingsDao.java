package com.example.budgetapp.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.budgetapp.data.model.SettingsEntity;

@Dao
public interface SettingsDao {

    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    SettingsEntity getSettings();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void save(SettingsEntity s);
}
