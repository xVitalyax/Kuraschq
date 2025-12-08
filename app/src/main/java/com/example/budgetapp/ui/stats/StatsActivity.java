package com.example.budgetapp.ui.stats;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.util.Prefs;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class StatsActivity extends AppCompatActivity {

    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private TextView tvAveragePerDay;
    private TextView tvMaxDay;

    private TransactionDao transactionDao;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        prefs = new Prefs(this);
        transactionDao = AppDatabase.getInstance(this).transactionDao();

        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvAveragePerDay = findViewById(R.id.tvAveragePerDay);
        tvMaxDay = findViewById(R.id.tvMaxDay);

        loadCurrentMonthStats();
    }

    private void loadCurrentMonthStats() {
        Executors.newSingleThreadExecutor().execute(() -> {
            long userId = prefs.getCurrentUserId();
            if (userId == -1) {
                return;
            }

            // границы текущего месяца
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date from = cal.getTime();

            cal.add(Calendar.MONTH, 1);
            Date to = cal.getTime();

            List<TransactionEntity> list = transactionDao.getByPeriod(userId, from, to);

            double totalIncome = 0;
            double totalExpense = 0;

            double[] perDayExpense = new double[32];

            Calendar tmp = Calendar.getInstance();
            for (TransactionEntity t : list) {
                if ("INCOME".equals(t.type)) {
                    totalIncome += t.amount;
                } else if ("EXPENSE".equals(t.type)) {
                    totalExpense += t.amount;

                    if (t.date != null) {
                        tmp.setTime(t.date);
                        int day = tmp.get(Calendar.DAY_OF_MONTH);
                        if (day >= 1 && day <= 31) {
                            perDayExpense[day] += t.amount;
                        }
                    }
                }
            }

            cal.setTime(from);
            int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
            double avgPerDay = daysInMonth > 0 ? totalExpense / daysInMonth : 0;

            double maxDayValue = 0;
            int maxDay = -1;
            for (int d = 1; d <= 31; d++) {
                if (perDayExpense[d] > maxDayValue) {
                    maxDayValue = perDayExpense[d];
                    maxDay = d;
                }
            }

            String currency = prefs.getCurrency();
            final String totalIncomeText = String.format(Locale.getDefault(),
                    "Доход за месяц: %.2f %s", totalIncome, currency);
            final String totalExpenseText = String.format(Locale.getDefault(),
                    "Расход за месяц: %.2f %s", totalExpense, currency);
            final String avgPerDayText = String.format(Locale.getDefault(),
                    "Средний расход в день: %.2f %s", avgPerDay, currency);

            final String maxDayText;
            if (maxDay > 0) {
                maxDayText = String.format(Locale.getDefault(),
                        "Самый дорогой день: %d число (%.2f %s)",
                        maxDay, maxDayValue, currency);
            } else {
                maxDayText = "Самый дорогой день: данных нет";
            }

            runOnUiThread(() -> {
                tvTotalIncome.setText(totalIncomeText);
                tvTotalExpense.setText(totalExpenseText);
                tvAveragePerDay.setText(avgPerDayText);
                tvMaxDay.setText(maxDayText);
            });
        });
    }
}
