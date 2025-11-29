package com.example.budgetapp.ui.calendar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.SettingsDao;
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.model.SettingsEntity;
import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.ui.export.ExportActivity;
import com.example.budgetapp.ui.goals.GoalsActivity;
import com.example.budgetapp.ui.main.MainActivity;
import com.example.budgetapp.ui.main.TransactionsAdapter;
import com.example.budgetapp.ui.tips.TipsActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;

public class CalendarActivity extends AppCompatActivity {

    private TransactionDao transactionDao;
    private SettingsDao settingsDao;

    private TextView tvDaySummary;
    private CalendarView calendarView;
    private TransactionsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        AppDatabase db = AppDatabase.getInstance(this);
        transactionDao = db.transactionDao();
        settingsDao = db.settingsDao();

        tvDaySummary = findViewById(R.id.tvDaySummary);
        calendarView = findViewById(R.id.calendarView);
        RecyclerView rvDayTransactions = findViewById(R.id.rvDayTransactions);

        adapter = new TransactionsAdapter((TransactionsAdapter.OnTransactionLongClickListener) null);
        rvDayTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvDayTransactions.setAdapter(adapter);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            loadDay(year, month, dayOfMonth);
        });

        Calendar cal = Calendar.getInstance();
        loadDay(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(CalendarActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_goals) {
                startActivity(new Intent(CalendarActivity.this, GoalsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_calendar) {
                return true;
            } else if (id == R.id.nav_export) {
                startActivity(new Intent(CalendarActivity.this, ExportActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_tips) {
                startActivity(new Intent(CalendarActivity.this, TipsActivity.class));
                finish();
                return true;
            }

            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_calendar);
    }

    private void loadDay(int year, int month, int dayOfMonth) {
        Executors.newSingleThreadExecutor().execute(() -> {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date from = cal.getTime();

            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date to = cal.getTime();

            List<TransactionEntity> list = transactionDao.getByPeriod(from, to);

            double expense = 0;
            for (TransactionEntity t : list) {
                if ("EXPENSE".equals(t.type)) {
                    expense += t.amount;
                }
            }

            SettingsEntity s = settingsDao.getSettings();
            if (s == null) {
                s = new SettingsEntity();
                s.id = 1;
                s.monthlyBudget = 0;
                s.currency = "₽";
                settingsDao.save(s);
            }
            String currency = s.currency;
            double finalExpense = expense;

            runOnUiThread(() -> {
                tvDaySummary.setText("Сумма за день: " + finalExpense + " " + currency);
                adapter.setItems(list);
            });
        });
    }
}
