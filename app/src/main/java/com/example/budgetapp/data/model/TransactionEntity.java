package com.example.budgetapp.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "transactions")
public class TransactionEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String type;

    public double amount;

    @NonNull
    public String category;

    @NonNull
    public Date date;

    public String note;
}
