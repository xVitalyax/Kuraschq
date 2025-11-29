package com.example.budgetapp.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "settings")
public class SettingsEntity {

    @PrimaryKey
    public int id = 1;

    public double monthlyBudget;

    public String currency;
}
