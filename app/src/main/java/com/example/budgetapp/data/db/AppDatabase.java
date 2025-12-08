package com.example.budgetapp.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.data.model.GoalEntity;
import com.example.budgetapp.data.model.UserEntity;

@Database(
        entities = {
                TransactionEntity.class,
                GoalEntity.class,
                UserEntity.class
        },
        version = 5,
        exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "budget.db"
                            )

                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public abstract TransactionDao transactionDao();
    public abstract GoalDao goalDao();
    public abstract UserDao userDao();
}
