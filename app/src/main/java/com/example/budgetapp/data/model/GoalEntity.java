package com.example.budgetapp.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "goals")
public class GoalEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;

    @NonNull
    public String name = "";

    public double targetAmount;

    public double savedAmount;

    public Date deadline;

    public GoalEntity() {
    }

    public int getProgressPercent() {
        if (targetAmount <= 0) return 0;
        double p = (savedAmount / targetAmount) * 100.0;
        if (p < 0) p = 0;
        if (p > 100) p = 100;
        return (int) Math.round(p);
    }

    @NonNull
    @Override
    public String toString() {
        return "GoalEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", targetAmount=" + targetAmount +
                ", savedAmount=" + savedAmount +
                ", deadline=" + (deadline != null ? deadline.toString() : "null") +
                '}';
    }
}
