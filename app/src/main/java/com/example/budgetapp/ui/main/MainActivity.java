package com.example.budgetapp.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.ui.add.AddTransactionActivity;
import com.example.budgetapp.ui.auth.LoginActivity;
import com.example.budgetapp.ui.calendar.CalendarActivity;
import com.example.budgetapp.ui.export.ExportActivity;
import com.example.budgetapp.ui.goals.GoalsActivity;
import com.example.budgetapp.ui.profile.ProfileActivity;
import com.example.budgetapp.ui.settings.SettingsActivity;
import com.example.budgetapp.util.Prefs;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String GOAL_PREFIX = "Цель:";

    private TransactionDao transactionDao;
    private Prefs prefs;

    private TextView tvMonthlyBudget;
    private TextView tvIncome;
    private TextView tvExpense;
    private TextView tvRemaining;
    private ProgressBar pbBudget;
    private RecyclerView rvTransactions;
    private TransactionsAdapter adapter;

    private final List<TransactionEntity> allTransactions = new ArrayList<>();
    private String currentFilter = "ALL";

    private double lastMonthlyBudget = 0.0;
    private double lastIncome = 0.0;
    private double lastExpense = 0.0;
    private double lastGoalExpenses = 0.0;
    private double lastNormalExpenses = 0.0;
    private String lastCurrency = "₽";

    private double lastBalance = 0.0;
    private double lastPercentUsed = 0.0;

    private static final int REQ_ADD = 1001;
    private static final int REQ_SETTINGS = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = new Prefs(this);
        transactionDao = AppDatabase.getInstance(this).transactionDao();

        prefs = new Prefs(this);
        if (!prefs.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        AppDatabase db = AppDatabase.getInstance(this);
        transactionDao = db.transactionDao();

        tvMonthlyBudget = findViewById(R.id.tvMonthlyBudget);
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);
        tvRemaining = findViewById(R.id.tvRemaining);
        pbBudget = findViewById(R.id.pbBudget);
        rvTransactions = findViewById(R.id.rvTransactions);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        RadioGroup rgFilter = findViewById(R.id.rgFilter);

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TransactionsAdapter(
                new ArrayList<>(),
                transaction -> showDeleteDialog(transaction)
        );
        rvTransactions.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
            startActivityForResult(intent, REQ_ADD);
        });

        tvMonthlyBudget.setOnClickListener(v -> showBudgetDetailsDialog());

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
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            }

            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_home);

        RadioButton rbAll = findViewById(R.id.rbAll);
        if (rbAll != null) rbAll.setChecked(true);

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
        Executors.newSingleThreadExecutor().execute(() -> {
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

            long userId = prefs.getCurrentUserId();
            List<TransactionEntity> list = transactionDao.getByPeriod(userId, from, to);


            double income = 0;
            double expense = 0;
            double goalExpenses = 0;

            for (TransactionEntity t : list) {
                if ("INCOME".equals(t.type)) {
                    income += t.amount;
                } else if ("EXPENSE".equals(t.type)) {
                    expense += t.amount;

                    if (t.category != null && t.category.startsWith(GOAL_PREFIX)) {
                        goalExpenses += t.amount;
                    }
                }
            }

            final double incomeFinal = income;
            final double expenseFinal = expense;
            final double goalExpensesFinal = goalExpenses;
            final double normalExpensesFinal = expenseFinal - goalExpensesFinal;

            final double monthlyBudget = prefs.getMonthlyBudget();
            final String currency = prefs.getCurrency();

            final double balance = monthlyBudget + incomeFinal - expenseFinal;

            final double percentUsed =
                    (monthlyBudget > 0) ? (expenseFinal * 100.0 / monthlyBudget) : 0.0;

            final double prevBalance = lastBalance;
            final double prevPercent = lastPercentUsed;

            runOnUiThread(() -> {
                tvMonthlyBudget.setText("Бюджет: " + formatMoney(monthlyBudget) + " " + currency);
                tvIncome.setText("Доход: " + formatMoney(incomeFinal) + " " + currency);
                tvExpense.setText("Расход: " + formatMoney(expenseFinal) + " " + currency);

                updateRemainingText(balance, currency);
                updateBudgetProgress(percentUsed);

                lastMonthlyBudget = monthlyBudget;
                lastIncome = incomeFinal;
                lastExpense = expenseFinal;
                lastGoalExpenses = goalExpensesFinal;
                lastNormalExpenses = normalExpensesFinal;
                lastCurrency = currency;

                showBudgetWarningsIfNeeded(
                        prevBalance, balance,
                        prevPercent, percentUsed,
                        monthlyBudget
                );

                allTransactions.clear();
                allTransactions.addAll(list);
                applyFilterAndShow();

                lastBalance = balance;
                lastPercentUsed = percentUsed;
            });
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
            tvRemaining.setText("Перерасход: " + formatMoney(over) + " " + currency);
            tvRemaining.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        } else {
            tvRemaining.setText("Осталось: " + formatMoney(remaining) + " " + currency);
            tvRemaining.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        }
    }


    private void updateBudgetProgress(double percentUsed) {
        if (pbBudget == null) return;

        int progress = (int) Math.max(0, Math.min(100, Math.round(percentUsed)));
        pbBudget.setProgress(progress);

        if (percentUsed < 60) {
            pbBudget.getProgressDrawable().setTint(
                    getResources().getColor(android.R.color.holo_green_dark));
        } else if (percentUsed < 90) {
            pbBudget.getProgressDrawable().setTint(
                    getResources().getColor(android.R.color.holo_orange_dark));
        } else {
            pbBudget.getProgressDrawable().setTint(
                    getResources().getColor(android.R.color.holo_red_dark));
        }
    }


    private void showBudgetWarningsIfNeeded(double prevBalance,
                                            double newBalance,
                                            double prevPercent,
                                            double newPercent,
                                            double monthlyBudget) {
        if (monthlyBudget <= 0) return;

        if (newPercent >= 80 && prevPercent < 80 && newPercent < 90) {
            Toast.makeText(
                    this,
                    "Внимание: потрачено больше 80% месячного бюджета",
                    Toast.LENGTH_LONG
            ).show();
        }

        if (newPercent >= 90 && prevPercent < 90 && newPercent < 100) {
            Toast.makeText(
                    this,
                    "Осторожно: больше 90% бюджета уже потрачено 😬",
                    Toast.LENGTH_LONG
            ).show();
        }

        if (newPercent >= 100 && prevPercent < 100) {
            new AlertDialog.Builder(this)
                    .setTitle("Бюджет исчерпан")
                    .setMessage("Ты потратил весь запланированный бюджет на месяц.\n" +
                            "Дальнейшие траты пойдут «в минус».")
                    .setPositiveButton("Понял", null)
                    .show();
        }

        if (newBalance < 0 && prevBalance >= 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Перерасход бюджета")
                    .setMessage("Расходы превысили бюджет с учётом доходов.\n" +
                            "Попробуй в ближайшие дни сократить траты.")
                    .setPositiveButton("Ок", null)
                    .show();
        }
    }



    private void showDeleteDialog(final TransactionEntity transaction) {
        String message = "Удалить операцию?\n\n" +
                "Тип: " + ("INCOME".equals(transaction.type) ? "Доход" : "Расход") + "\n" +
                "Сумма: " + formatMoney(transaction.amount) + "\n" +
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


    private void showBudgetDetailsDialog() {
        double remaining = lastMonthlyBudget + lastIncome - lastExpense;

        double percentUsed = 0;
        if (lastMonthlyBudget > 0) {
            percentUsed = (lastExpense * 100.0) / lastMonthlyBudget;
            if (percentUsed < 0) percentUsed = 0;
        }

        Calendar c = Calendar.getInstance();
        int day = c.get(Calendar.DAY_OF_MONTH);
        int maxDay = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        int daysLeft = maxDay - day + 1;
        double dailyLimit = 0;
        if (daysLeft > 0 && remaining > 0) {
            dailyLimit = remaining / daysLeft;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Бюджет: ").append(formatMoney(lastMonthlyBudget)).append(" ").append(lastCurrency).append("\n");
        sb.append("Доход: ").append(formatMoney(lastIncome)).append(" ").append(lastCurrency).append("\n");
        sb.append("Расходы всего: ").append(formatMoney(lastExpense)).append(" ").append(lastCurrency).append("\n");
        sb.append("   • на цели: ").append(formatMoney(lastGoalExpenses)).append(" ").append(lastCurrency).append("\n");
        sb.append("   • остальные: ").append(formatMoney(lastNormalExpenses)).append(" ").append(lastCurrency).append("\n");
        sb.append("Остаток: ").append(formatMoney(remaining)).append(" ").append(lastCurrency).append("\n\n");

        sb.append("Использовано бюджета: ")
                .append(String.format(Locale.getDefault(), "%.1f", percentUsed))
                .append(" %\n");

        if (dailyLimit > 0) {
            sb.append("Рекомендуемый лимит на день: ")
                    .append(String.format(Locale.getDefault(), "%.2f", dailyLimit))
                    .append(" ")
                    .append(lastCurrency)
                    .append("\n");
        } else {
            sb.append("Лимит на день: не считается (бюджет не задан или уже в минусе)\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Детали бюджета")
                .setMessage(sb.toString())
                .setPositiveButton("OK", null)
                .setNeutralButton("Изменить бюджет", (dialog, which) -> {
                    Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                    startActivityForResult(intent, REQ_SETTINGS);
                })
                .show();
    }


    private String formatMoney(double value) {
        return String.format(Locale.getDefault(), "%.2f", value);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_ADD || requestCode == REQ_SETTINGS) {
            loadDataForCurrentMonth();
        }
    }
}
