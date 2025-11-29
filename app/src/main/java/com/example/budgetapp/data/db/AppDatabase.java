package com.example.budgetapp.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.budgetapp.data.model.GoalEntity;
import com.example.budgetapp.data.model.SettingsEntity;
import com.example.budgetapp.data.model.TipEntity;
import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.data.model.UserEntity;

@Database(
        entities = {
                TransactionEntity.class,
                GoalEntity.class,
                UserEntity.class,
                SettingsEntity.class,
                TipEntity.class
        },
        version = 1,
        exportSchema = false
)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract TransactionDao transactionDao();
    public abstract GoalDao goalDao();
    public abstract UserDao userDao();
    public abstract SettingsDao settingsDao();
    public abstract TipDao tipDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "budget_app.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
