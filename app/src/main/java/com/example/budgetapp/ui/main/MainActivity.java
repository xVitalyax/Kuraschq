package com.example.budgetapp.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.SettingsDao;
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.model.SettingsEntity;
import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.ui.add.AddTransactionActivity;
import com.example.budgetapp.ui.calendar.CalendarActivity;
import com.example.budgetapp.ui.export.ExportActivity;
import com.example.budgetapp.ui.goals.GoalsActivity;
import com.example.budgetapp.ui.settings.SettingsActivity;
import com.example.budgetapp.ui.tips.TipsActivity;
import com.example.budgetapp.util.Prefs;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TransactionDao transactionDao;
    private SettingsDao settingsDao;
    private Prefs prefs;

    private TextView tvMonthlyBudget, tvIncome, tvExpense, tvRemaining;
    private RecyclerView rvTransactions;
    private TransactionsAdapter adapter;

    private final List<TransactionEntity> allTransactions = new ArrayList<>();
    private String currentFilter = "ALL";

    private static final int REQ_ADD = 1001;
    private static final int REQ_SETTINGS = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        AppDatabase db = AppDatabase.getInstance(this);
        transactionDao = db.transactionDao();
        settingsDao = db.settingsDao();   // 👈 берём DAO настроек
        prefs = new Prefs(this);          // сейчас только для авторизации, если используешь

        tvMonthlyBudget = findViewById(R.id.tvMonthlyBudget);
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);
        tvRemaining = findViewById(R.id.tvRemaining);
        rvTransactions = findViewById(R.id.rvTransactions);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        RadioGroup rgFilter = findViewById(R.id.rgFilter);

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TransactionsAdapter(
                new ArrayList<TransactionEntity>(),
                new TransactionsAdapter.OnTransactionLongClickListener() {
                    @Override
                    public void onLongClick(TransactionEntity transaction) {
                        showDeleteDialog(transaction);
                    }
                }
        );
        rvTransactions.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
            startActivityForResult(intent, REQ_ADD);
        });

        tvMonthlyBudget.setOnLongClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivityForResult(intent, REQ_SETTINGS);
            return true;
        });

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_goals) {
                startActivity(new Intent(MainActivity.this, GoalsActivity.class));
                return true;
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(MainActivity.this, CalendarActivity.class));
                return true;
            } else if (id == R.id.nav_export) {
                startActivity(new Intent(MainActivity.this, ExportActivity.class));
                return true;
            } else if (id == R.id.nav_tips) {
                startActivity(new Intent(MainActivity.this, TipsActivity.class));
                return true;
            }
            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_home);

        rgFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbAll) {
                currentFilter = "ALL";
            } else if (checkedId == R.id.rbIncome) {
                currentFilter = "INCOME";
            } else if (checkedId == R.id.rbExpense) {
                currentFilter = "EXPENSE";
            }
            applyFilterAndShow();
        });

        loadDataForCurrentMonth();
    }

    private void loadDataForCurrentMonth() {
        Executors.newSingleThreadExecutor().execute(new Runnable() {
            @Override
            public void run() {
                // границы текущего месяца
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.DAY_OF_MONTH, 1);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                Date from = cal.getTime();

                cal.add(Calendar.MONTH, 1);
                cal.add(Calendar.MILLISECOND, -1);
                Date to = cal.getTime();

                final List<TransactionEntity> list = transactionDao.getByPeriod(from, to);

                double income = 0;
                double expense = 0;
                for (TransactionEntity t : list) {
                    if ("INCOME".equals(t.type)) {
                        income += t.amount;
                    } else if ("EXPENSE".equals(t.type)) {
                        expense += t.amount;
                    }
                }

                final double incomeFinal = income;
                final double expenseFinal = expense;

                SettingsEntity settings = settingsDao.getSettings();
                if (settings == null) {
                    settings = new SettingsEntity();
                    settings.id = 1;
                    settings.monthlyBudget = 0;
                    settings.currency = "₽";
                    settingsDao.save(settings);
                }

                final double monthlyBudget = settings.monthlyBudget;
                final String currency = settings.currency;

                final double balance = monthlyBudget + incomeFinal - expenseFinal;

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        tvMonthlyBudget.setText("Бюджет: " + monthlyBudget + " " + currency);
                        tvIncome.setText("Доход: " + incomeFinal + " " + currency);
                        tvExpense.setText("Расход: " + expenseFinal + " " + currency);

                        updateRemainingText(balance, currency);

                        allTransactions.clear();
                        allTransactions.addAll(list);
                        applyFilterAndShow();
                    }
                });
            }
        });
    }

    private void applyFilterAndShow() {
        List<TransactionEntity> filtered = new ArrayList<>();

        for (TransactionEntity t : allTransactions) {
            if ("ALL".equals(currentFilter)) {
                filtered.add(t);
            } else if ("INCOME".equals(currentFilter) && "INCOME".equals(t.type)) {
                filtered.add(t);
            } else if ("EXPENSE".equals(currentFilter) && "EXPENSE".equals(t.type)) {
                filtered.add(t);
            }
        }

        adapter.setItems(filtered);
    }

    private void updateRemainingText(double remaining, String currency) {
        if (remaining < 0) {
            double over = -remaining;
            tvRemaining.setText("Перерасход: " + over + " " + currency);
            tvRemaining.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else {
            tvRemaining.setText("Осталось: " + remaining + " " + currency);
            tvRemaining.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        }
    }

    private void showDeleteDialog(final TransactionEntity transaction) {
        String message = "Удалить операцию?\n\n" +
                "Тип: " + ("INCOME".equals(transaction.type) ? "Доход" : "Расход") + "\n" +
                "Сумма: " + transaction.amount + "\n" +
                "Категория: " + (transaction.category != null ? transaction.category : "Без категории");

        new AlertDialog.Builder(this)
                .setTitle("Удалить операцию")
                .setMessage(message)
                .setPositiveButton("Удалить", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        transactionDao.delete(transaction);
                        loadDataForCurrentMonth();
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_ADD || requestCode == REQ_SETTINGS) {
            loadDataForCurrentMonth();
        }
    }
}
