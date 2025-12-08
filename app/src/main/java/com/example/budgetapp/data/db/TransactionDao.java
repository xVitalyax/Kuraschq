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

    @Query("SELECT * FROM transactions " +
            "WHERE userId = :userId AND date BETWEEN :from AND :to " +
            "ORDER BY date DESC")
    List<TransactionEntity> getByPeriod(long userId, Date from, Date to);

    @Delete
    void delete(TransactionEntity t);

    @Query("DELETE FROM transactions WHERE userId = :userId")
    void deleteAllByUser(long userId);
}
