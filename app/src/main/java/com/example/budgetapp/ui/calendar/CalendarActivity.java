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
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.ui.export.ExportActivity;
import com.example.budgetapp.ui.goals.GoalsActivity;
import com.example.budgetapp.ui.main.MainActivity;
import com.example.budgetapp.ui.main.TransactionsAdapter;
import com.example.budgetapp.ui.profile.ProfileActivity;
import com.example.budgetapp.util.Prefs;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;

public class CalendarActivity extends AppCompatActivity {

    private TransactionDao transactionDao;
    private Prefs prefs;
    private TextView tvDaySummary;
    private TransactionsAdapter adapter;
    private CalendarView calendarView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        transactionDao = AppDatabase.getInstance(this).transactionDao();
        prefs = new Prefs(this);

        tvDaySummary = findViewById(R.id.tvDaySummary);
        calendarView = findViewById(R.id.calendarView);
        RecyclerView rvDayTransactions = findViewById(R.id.rvDayTransactions);

        adapter = new TransactionsAdapter((TransactionsAdapter.OnTransactionLongClickListener) null);
        rvDayTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvDayTransactions.setAdapter(adapter);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) ->
                loadDay(year, month, dayOfMonth));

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
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(CalendarActivity.this, ProfileActivity.class));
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

            long userId = prefs.getCurrentUserId();
            List<TransactionEntity> list = transactionDao.getByPeriod(userId, from, to);


            double expense = 0;
            for (TransactionEntity t : list) {
                if ("EXPENSE".equals(t.type)) {
                    expense += t.amount;
                }
            }

            double e = expense;
            String currency = prefs.getCurrency();

            runOnUiThread(() -> {
                tvDaySummary.setText("Сумма за день: " + e + " " + currency);
                adapter.setItems(list);
            });
        });
    }
}
