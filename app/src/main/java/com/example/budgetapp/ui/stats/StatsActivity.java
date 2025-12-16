package com.example.budgetapp.ui.stats;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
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
    private LinearLayout chartContainer;

    private TransactionDao transactionDao;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 🌓 применяем тему
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        prefs = new Prefs(this);
        transactionDao = AppDatabase.getInstance(this).transactionDao();

        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvAveragePerDay = findViewById(R.id.tvAveragePerDay);
        tvMaxDay = findViewById(R.id.tvMaxDay);
        chartContainer = findViewById(R.id.chartContainer);

        loadCurrentMonthStats();
    }

    private void loadCurrentMonthStats() {
        Executors.newSingleThreadExecutor().execute(() -> {
            long userId = prefs.getCurrentUserId();
            if (userId == -1) {
                return;
            }

            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date from = cal.getTime();

            int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

            cal.add(Calendar.MONTH, 1);
            Date to = cal.getTime();

            // ⚠️ DAO: getByPeriod(long userId, Date from, Date to)
            List<TransactionEntity> list = transactionDao.getByPeriod(userId, from, to);

            double totalIncome = 0;
            double totalExpense = 0;

            double[] perDayExpense = new double[daysInMonth + 1];

            Calendar tmp = Calendar.getInstance();
            for (TransactionEntity t : list) {
                if ("INCOME".equals(t.type)) {
                    totalIncome += t.amount;
                } else if ("EXPENSE".equals(t.type)) {
                    totalExpense += t.amount;

                    if (t.date != null) {
                        tmp.setTime(t.date);
                        int day = tmp.get(Calendar.DAY_OF_MONTH);
                        if (day >= 1 && day <= daysInMonth) {
                            perDayExpense[day] += t.amount;
                        }
                    }
                }
            }

            double avgPerDay = daysInMonth > 0 ? totalExpense / daysInMonth : 0;

            double maxDayValue = 0;
            int maxDay = -1;
            for (int d = 1; d <= daysInMonth; d++) {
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
            if (maxDay > 0 && maxDayValue > 0) {
                maxDayText = String.format(Locale.getDefault(),
                        "Самый дорогой день: %d число (%.2f %s)",
                        maxDay, maxDayValue, currency);
            } else {
                maxDayText = "Самый дорогой день: данных нет";
            }

            final double[] perDayExpenseFinal = perDayExpense;
            final double maxDayValueFinal = maxDayValue;
            final int daysInMonthFinal = daysInMonth;

            runOnUiThread(() -> {
                tvTotalIncome.setText(totalIncomeText);
                tvTotalExpense.setText(totalExpenseText);
                tvAveragePerDay.setText(avgPerDayText);
                tvMaxDay.setText(maxDayText);

                buildChart(perDayExpenseFinal, maxDayValueFinal, daysInMonthFinal);
            });
        });
    }

    private void buildChart(double[] perDayExpense, double maxValue, int daysInMonth) {
        chartContainer.removeAllViews();

        // Если данных нет вообще – рисуем "плоский" график с нулевыми столбиками
        if (maxValue <= 0) {
            maxValue = 1; // чтобы не делить на 0
        }

        int maxBarHeightDp = 160;
        float density = getResources().getDisplayMetrics().density;
        int maxBarHeightPx = (int) (maxBarHeightDp * density);

        int barWidthDp = 20;
        int barMarginDp = 6;
        int barWidthPx = (int) (barWidthDp * density);
        int barMarginPx = (int) (barMarginDp * density);

        int barColor = resolveAttrColor(android.R.attr.colorAccent);
        int textColor = resolveAttrColor(android.R.attr.textColorPrimary);

        for (int day = 1; day <= daysInMonth; day++) {
            double value = perDayExpense[day];

            LinearLayout dayLayout = new LinearLayout(this);
            dayLayout.setOrientation(LinearLayout.VERTICAL);
            dayLayout.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            LinearLayout.LayoutParams dayLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
            );
            dayLp.setMargins(barMarginPx, 0, barMarginPx, 0);
            dayLayout.setLayoutParams(dayLp);

            // если value = 0 – рисуем маленький "штрих", чтобы хоть что-то было видно
            int barHeightPx;
            if (value <= 0) {
                barHeightPx = (int) (maxBarHeightPx * 0.05f); // 5% высоты
            } else {
                barHeightPx = (int) (maxBarHeightPx * (value / maxValue));
            }

            View barView = new View(this);
            LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                    barWidthPx,
                    barHeightPx
            );
            barView.setLayoutParams(barLp);
            barView.setBackgroundColor(barColor);

            TextView tvDay = new TextView(this);
            tvDay.setText(String.valueOf(day));
            tvDay.setTextColor(textColor);
            tvDay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
            tvDay.setGravity(Gravity.CENTER_HORIZONTAL);
            tvDay.setPadding(0, (int) (4 * density), 0, 0);

            dayLayout.addView(barView);
            dayLayout.addView(tvDay);

            chartContainer.addView(dayLayout);
        }
    }

    private int resolveAttrColor(int attr) {
        TypedValue typedValue = new TypedValue();
        getTheme().resolveAttribute(attr, typedValue, true);
        return typedValue.data;
    }
}
