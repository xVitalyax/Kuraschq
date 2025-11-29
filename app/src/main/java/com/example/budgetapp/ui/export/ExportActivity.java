package com.example.budgetapp.ui.export;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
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
import com.example.budgetapp.ui.tips.TipsActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;

public class ExportActivity extends AppCompatActivity {

    private TransactionDao transactionDao;
    private TextView tvExportResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_export);

        transactionDao = AppDatabase.getInstance(this).transactionDao();

        Button btnExportCsv = findViewById(R.id.btnExportCsv);
        tvExportResult = findViewById(R.id.tvExportResult);

        btnExportCsv.setOnClickListener(v -> exportCurrentMonthCsv());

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
                return true;
            } else if (id == R.id.nav_tips) {
                startActivity(new Intent(ExportActivity.this, TipsActivity.class));
                finish();
                return true;
            }

            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_export);
    }

    private void exportCurrentMonthCsv() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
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

                List<TransactionEntity> list = transactionDao.getByPeriod(from, to);

                StringBuilder sb = new StringBuilder();
                sb.append("id,type,amount,category,date,note\n");
                for (TransactionEntity t : list) {
                    sb.append(t.id).append(",");
                    sb.append(t.type).append(",");
                    sb.append(t.amount).append(",");
                    String cat = (t.category == null) ? "" : t.category;
                    sb.append("\"").append(cat.replace("\"", "\"\"")).append("\",");
                    sb.append(t.date != null ? t.date.getTime() : "").append(",");
                    sb.append("\"");
                    if (t.note != null) sb.append(t.note.replace("\"","\"\""));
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
                    tvExportResult.setText("CSV сохранён:\n" + path);
                    Toast.makeText(this, "Экспорт успешен ✅", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Ошибка экспорта: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }
}
