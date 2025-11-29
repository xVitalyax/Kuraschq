package com.example.budgetapp.data.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.budgetapp.data.model.GoalEntity;

import java.util.List;

@Dao
public interface GoalDao {

    @Insert
    long insert(GoalEntity goal);

    @Update
    void update(GoalEntity goal);

    @Query("SELECT * FROM goals ORDER BY deadline ASC")
    List<GoalEntity> getAll();

    @Query("UPDATE goals SET savedAmount = savedAmount + :amount WHERE id = :goalId")
    void addToGoal(long goalId, double amount);

    @Delete
    void delete(GoalEntity goal);
}
