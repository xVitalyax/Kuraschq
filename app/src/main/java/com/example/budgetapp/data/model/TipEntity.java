package com.example.budgetapp.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tips")
public class TipEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String text;
}
