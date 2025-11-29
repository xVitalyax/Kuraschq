package com.example.budgetapp.data.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.budgetapp.data.model.TransactionEntity;

import java.util.Date;
import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    long insert(TransactionEntity t);

    @Delete
    void delete(TransactionEntity t);

    @Query("SELECT * FROM transactions WHERE date >= :from AND date < :to ORDER BY date DESC")
    List<TransactionEntity> getByPeriod(Date from, Date to);
}
