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
import java.util.concurrent.Executors;

public class StatsActivity extends AppCompatActivity {

    private TransactionDao transactionDao;
    private Prefs prefs;

    private TextView tvSummary, tvDailyAvg, tvPrediction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        transactionDao = AppDatabase.getInstance(this).transactionDao();
        prefs = new Prefs(this);

        tvSummary = findViewById(R.id.tvSummary);
        tvDailyAvg = findViewById(R.id.tvDailyAvg);
        tvPrediction = findViewById(R.id.tvPrediction);

        loadStats();
    }

    private void loadStats() {
        Executors.newSingleThreadExecutor().execute(() -> {
            Calendar cal = Calendar.getInstance();
            int currentDay = cal.get(Calendar.DAY_OF_MONTH);
            int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date from = cal.getTime();

            cal.add(Calendar.MONTH, 1);
            cal.add(Calendar.MILLISECOND, -1);
            Date to = cal.getTime();

            List<TransactionEntity> list = transactionDao.getByPeriod(from, to);

            double income = 0;
            double expense = 0;
            for (TransactionEntity t : list) {
                if ("INCOME".equals(t.type)) {
                    income += t.amount;
                } else if ("EXPENSE".equals(t.type)) {
                    expense += t.amount;
                }
            }

            double dailyAvg = currentDay > 0 ? expense / currentDay : 0;
            double predicted = dailyAvg * daysInMonth;
            double budget = prefs.getMonthlyBudget();

            String currency = prefs.getCurrency();

            String summaryText = "За месяц:\n" +
                    "Доход: " + income + " " + currency + "\n" +
                    "Расход: " + expense + " " + currency + "\n" +
                    "Бюджет: " + budget + " " + currency;

            String dailyText = "Средний расход в день: " +
                    String.format("%.2f", dailyAvg) + " " + currency;

            String predictionText = "Если тратить так же, к концу месяца выйдет ~ " +
                    String.format("%.2f", predicted) + " " + currency;

            runOnUiThread(() -> {
                tvSummary.setText(summaryText);
                tvDailyAvg.setText(dailyText);
                tvPrediction.setText(predictionText);
            });
        });
    }
}
