package com.example.budgetapp.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.budgetapp.data.model.GoalEntity;

import java.util.List;

@Dao
public interface GoalDao {

    @Insert
    long insert(GoalEntity goal);

    @Update
    void update(GoalEntity goal);

    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY deadline ASC")
    List<GoalEntity> getAll(long userId);

    @Query("UPDATE goals SET savedAmount = savedAmount + :amount WHERE id = :goalId")
    void addToGoal(long goalId, double amount);

    @Delete
    void delete(GoalEntity goal);

    @Query("DELETE FROM goals WHERE userId = :userId")
    void deleteAllByUser(long userId);
}
