package com.example.budgetapp.ui.export;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.ui.calendar.CalendarActivity;
import com.example.budgetapp.ui.goals.GoalsActivity;
import com.example.budgetapp.ui.main.MainActivity;
import com.example.budgetapp.ui.profile.ProfileActivity;
import com.example.budgetapp.util.Prefs;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class ExportActivity extends AppCompatActivity {

    private TransactionDao transactionDao;
    private Prefs prefs;

    private TextView tvExportResult;

    // элементы отчёта
    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private TextView tvAveragePerDay;
    private TextView tvMaxDay;
    private LinearLayout chartContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 🌓 применяем тему
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export);

        prefs = new Prefs(this);
        AppDatabase db = AppDatabase.getInstance(this);
        transactionDao = db.transactionDao();

        // UI экспорт
        Button btnExportCsv = findViewById(R.id.btnExportCsv);
        tvExportResult = findViewById(R.id.tvExportResult);

        // UI отчёт + график
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvAveragePerDay = findViewById(R.id.tvAveragePerDay);
        tvMaxDay = findViewById(R.id.tvMaxDay);
        chartContainer = findViewById(R.id.chartContainer);

        // 🔻 нижняя навигация
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(ExportActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_goals) {
                startActivity(new Intent(ExportActivity.this, GoalsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(ExportActivity.this, CalendarActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_export) {
                // уже здесь
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(ExportActivity.this, ProfileActivity.class));
                finish();
                return true;
            }

            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_export);

        // кнопка экспорта
        btnExportCsv.setOnClickListener(v -> exportCurrentMonthCsv());

        // сразу грузим статистику + строим график
        loadCurrentMonthStats();
    }

    // 📤 Экспорт в CSV + текстовый результат в приложении
    private void exportCurrentMonthCsv() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                long userId = prefs.getCurrentUserId();
                if (userId == -1) {
                    runOnUiThread(() -> Toast.makeText(
                            this,
                            "Сначала войди в аккаунт",
                            Toast.LENGTH_SHORT
                    ).show());
                    return;
                }

                Calendar cal = Calendar.getInstance();
                int year = cal.get(Calendar.YEAR);
                int month = cal.get(Calendar.MONTH) + 1;

                cal.set(Calendar.DAY_OF_MONTH, 1);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);
                Date from = cal.getTime();

                cal.add(Calendar.MONTH, 1);
                Date to = cal.getTime();

                // ⚠️ В DAO должен быть метод:
                // List<TransactionEntity> getByPeriod(long userId, Date from, Date to);
                List<TransactionEntity> list = transactionDao.getByPeriod(userId, from, to);

                StringBuilder sb = new StringBuilder();
                sb.append("id,type,amount,category,date,note\n");
                for (TransactionEntity t : list) {
                    sb.append(t.id).append(",");
                    sb.append(t.type).append(",");
                    sb.append(t.amount).append(",");
                    sb.append("\"")
                            .append(t.category != null ? t.category.replace("\"", "\"\"") : "")
                            .append("\",");
                    sb.append(t.date != null ? t.date.getTime() : 0).append(",");
                    sb.append("\"");
                    if (t.note != null) {
                        sb.append(t.note.replace("\"", "\"\""));
                    }
                    sb.append("\"");
                    sb.append("\n");
                }

                File dir = getExternalFilesDir(null);
                if (dir == null) throw new RuntimeException("Нет внешнего каталога");

                String fileName = "budget_" + year + "_" + month + ".csv";
                File file = new File(dir, fileName);

                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
                }

                String path = file.getAbsolutePath();

                runOnUiThread(() -> {
                    String msg = "CSV сохранён:\n" + path +
                            "\nСтрок: " + list.size();
                    tvExportResult.setText(msg);
                    Toast.makeText(this, "Экспорт завершён ✅", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Ошибка экспорта: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    // 📊 Загрузка статистики за текущий месяц и построение графика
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

            List<TransactionEntity> list = transactionDao.getByPeriod(userId, from, to);

            double totalIncome = 0;
            double totalExpense = 0;

            // по дням: сколько доходов и расходов
            double[] perDayIncome = new double[daysInMonth + 1];
            double[] perDayExpense = new double[daysInMonth + 1];

            Calendar tmp = Calendar.getInstance();
            for (TransactionEntity t : list) {
                if (t.date == null) continue;

                tmp.setTime(t.date);
                int day = tmp.get(Calendar.DAY_OF_MONTH);
                if (day < 1 || day > daysInMonth) continue;

                if ("INCOME".equals(t.type)) {
                    totalIncome += t.amount;
                    perDayIncome[day] += t.amount;
                } else if ("EXPENSE".equals(t.type)) {
                    totalExpense += t.amount;
                    perDayExpense[day] += t.amount;
                }
            }

            double avgPerDay = daysInMonth > 0 ? totalExpense / daysInMonth : 0;

            // самый дорогой день по расходам
            double maxDayExpense = 0;
            int maxDay = -1;
            for (int d = 1; d <= daysInMonth; d++) {
                if (perDayExpense[d] > maxDayExpense) {
                    maxDayExpense = perDayExpense[d];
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
            if (maxDay > 0 && maxDayExpense > 0) {
                maxDayText = String.format(Locale.getDefault(),
                        "Самый дорогой день по расходам: %d число (%.2f %s)",
                        maxDay, maxDayExpense, currency);
            } else {
                maxDayText = "Самый дорогой день: данных нет";
            }

            final double[] perDayIncomeFinal = perDayIncome;
            final double[] perDayExpenseFinal = perDayExpense;

            runOnUiThread(() -> {
                tvTotalIncome.setText(totalIncomeText);
                tvTotalExpense.setText(totalExpenseText);
                tvAveragePerDay.setText(avgPerDayText);
                tvMaxDay.setText(maxDayText);

                buildChart(perDayIncomeFinal, perDayExpenseFinal, daysInMonth);
            });
        });
    }

    /**
     * График:
     *  - показываем только дни, где были операции
     *  - если доход >= расход → зелёный столбик вверх (большой) и маленький красный вниз
     *  - если расход > доход → маленький зелёный вверх и большой красный вниз
     *  - под каждым столбиком – номер дня (01, 02, 03…)
     */
    private void buildChart(double[] perDayIncome, double[] perDayExpense, int daysInMonth) {
        chartContainer.removeAllViews();

        double[] perDayNet = new double[daysInMonth + 1];
        double maxAbsNet = 0;
        boolean hasAnyDay = false;

        // считаем net и максимум по модулю
        for (int day = 1; day <= daysInMonth; day++) {
            double income = perDayIncome[day];
            double expense = perDayExpense[day];

            if (income == 0 && expense == 0) continue; // не было операций

            hasAnyDay = true;
            double net = income - expense;
            perDayNet[day] = net;

            double abs = Math.abs(net);
            if (abs > maxAbsNet) {
                maxAbsNet = abs;
            }
        }

        if (!hasAnyDay) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("За этот месяц ещё нет операций");
            tvEmpty.setTextColor(resolveAttrColor(android.R.attr.textColorSecondary));
            tvEmpty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            chartContainer.addView(tvEmpty);
            return;
        }

        if (maxAbsNet <= 0) {
            maxAbsNet = 1; // чтобы не делить на ноль
        }

        int maxBarHeightDp = 70; // максимум вверх и вниз
        float density = getResources().getDisplayMetrics().density;
        int maxBarHeightPx = (int) (maxBarHeightDp * density);

        int barWidthDp = 20;
        int barMarginDp = 6;
        int barWidthPx = (int) (barWidthDp * density);
        int barMarginPx = (int) (barMarginDp * density);

        int positiveColor = getResources().getColor(android.R.color.holo_green_light);
        int negativeColor = getResources().getColor(android.R.color.holo_red_light);
        int axisColor = resolveAttrColor(android.R.attr.textColorSecondary);
        int textColor = resolveAttrColor(android.R.attr.textColorPrimary);

        for (int day = 1; day <= daysInMonth; day++) {
            double income = perDayIncome[day];
            double expense = perDayExpense[day];
            double net = perDayNet[day];

            if (income == 0 && expense == 0) {
                continue; // показываем только дни с операциями
            }

            // контейнер дня (вертикальный)
            LinearLayout dayLayout = new LinearLayout(this);
            dayLayout.setOrientation(LinearLayout.VERTICAL);
            dayLayout.setGravity(Gravity.CENTER_HORIZONTAL);

            LinearLayout.LayoutParams dayLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            dayLp.setMargins(barMarginPx, 0, barMarginPx, 0);
            dayLayout.setLayoutParams(dayLp);

            // верхний бар (доходная часть)
            View positiveBar = new View(this);
            // ось нуля
            View axis = new View(this);
            // нижний бар (расходная часть)
            View negativeBar = new View(this);

            int positiveHeight;
            int negativeHeight;

            if (net > 0) {
                // День в плюсе: зелёный вверх – большой, красный вниз – маленький
                positiveHeight = (int) (maxBarHeightPx * (Math.abs(net) / maxAbsNet));
                if (positiveHeight < (int) (maxBarHeightPx * 0.2f)) {
                    positiveHeight = (int) (maxBarHeightPx * 0.2f);
                }
                negativeHeight = (int) (maxBarHeightPx * 0.15f);
            } else if (net < 0) {
                // День в минусе: красный вниз – большой, зелёный вверх – маленький
                negativeHeight = (int) (maxBarHeightPx * (Math.abs(net) / maxAbsNet));
                if (negativeHeight < (int) (maxBarHeightPx * 0.2f)) {
                    negativeHeight = (int) (maxBarHeightPx * 0.2f);
                }
                positiveHeight = (int) (maxBarHeightPx * 0.15f);
            } else {
                // net == 0, но есть операции → оба маленькие
                positiveHeight = (int) (maxBarHeightPx * 0.2f);
                negativeHeight = (int) (maxBarHeightPx * 0.2f);
            }

            LinearLayout.LayoutParams posLp = new LinearLayout.LayoutParams(
                    barWidthPx,
                    positiveHeight
            );
            positiveBar.setLayoutParams(posLp);
            positiveBar.setBackgroundColor(positiveColor);

            LinearLayout.LayoutParams axisLp = new LinearLayout.LayoutParams(
                    barWidthPx,
                    (int) (2 * density)
            );
            axis.setLayoutParams(axisLp);
            axis.setBackgroundColor(axisColor);

            LinearLayout.LayoutParams negLp = new LinearLayout.LayoutParams(
                    barWidthPx,
                    negativeHeight
            );
            negativeBar.setLayoutParams(negLp);
            negativeBar.setBackgroundColor(negativeColor);

            // 🔹 Подпись дня
            TextView tvDay = new TextView(this);
            tvDay.setText(String.format(Locale.getDefault(), "%02d", day)); // 01, 02, 03...
            tvDay.setTextColor(textColor);
            tvDay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            tvDay.setGravity(Gravity.CENTER_HORIZONTAL);
            tvDay.setPadding(0, (int) (4 * density), 0, 0);

            // порядок: вверх → ось → вниз → номер дня
            dayLayout.addView(positiveBar);
            dayLayout.addView(axis);
            dayLayout.addView(negativeBar);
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
