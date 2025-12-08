package com.example.budgetapp.ui.goals;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.GoalDao;
import com.example.budgetapp.data.model.GoalEntity;
import com.example.budgetapp.ui.calendar.CalendarActivity;
import com.example.budgetapp.ui.export.ExportActivity;
import com.example.budgetapp.ui.main.MainActivity;
import com.example.budgetapp.ui.profile.ProfileActivity;
import com.example.budgetapp.util.Prefs;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;

public class GoalsActivity extends AppCompatActivity {

    private GoalDao goalDao;
    private GoalsAdapter adapter;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goals);

        prefs = new Prefs(this);
        AppDatabase db = AppDatabase.getInstance(this);
        goalDao = db.goalDao();

        RecyclerView rvGoals = findViewById(R.id.rvGoals);
        Button btnAddGoal = findViewById(R.id.btnAddGoal);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        adapter = new GoalsAdapter(
                goal -> showAddMoneyDialog(goal),   // обычный клик
                goal -> showDeleteGoalDialog(goal)  // долгий клик
        );
        rvGoals.setLayoutManager(new LinearLayoutManager(this));
        rvGoals.setAdapter(adapter);

        btnAddGoal.setOnClickListener(v -> showCreateGoalDialog());

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(GoalsActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_goals) {
                // уже здесь
                return true;
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(GoalsActivity.this, CalendarActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_export) {
                startActivity(new Intent(GoalsActivity.this, ExportActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(GoalsActivity.this, ProfileActivity.class));
                finish();
                return true;
            }

            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_goals);

        loadGoals();
    }

    private void loadGoals() {
        Executors.newSingleThreadExecutor().execute(() -> {
            long userId = prefs.getCurrentUserId();
            List<GoalEntity> list = goalDao.getAll(userId);
            runOnUiThread(() -> adapter.setItems(list));
        });
    }

    private void showCreateGoalDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Новая цель");

        final EditText etName = new EditText(this);
        etName.setHint("Название (например, ноутбук)");

        final EditText etAmount = new EditText(this);
        etAmount.setHint("Сумма");
        etAmount.setInputType(
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        final EditText etDeadline = new EditText(this);
        etDeadline.setHint("Дедлайн (выбери дату)");
        etDeadline.setFocusable(false);

        Calendar cal = Calendar.getInstance();
        DatePickerDialog.OnDateSetListener listener = (view, year, month, dayOfMonth) -> {
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            etDeadline.setText(dayOfMonth + "." + (month + 1) + "." + year);
        };

        etDeadline.setOnClickListener(v -> new DatePickerDialog(
                this,
                listener,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show());

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);
        layout.addView(etName);
        layout.addView(etAmount);
        layout.addView(etDeadline);

        builder.setView(layout);

        builder.setPositiveButton("Создать", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();

            if (name.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Заполни название и сумму", Toast.LENGTH_SHORT).show();
                return;
            }

            double target;
            try {
                target = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Некорректная сумма", Toast.LENGTH_SHORT).show();
                return;
            }

            Date deadline = cal.getTime();

            GoalEntity g = new GoalEntity();
            g.userId = prefs.getCurrentUserId();
            g.name = name;
            g.targetAmount = target;
            g.savedAmount = 0;
            g.deadline = deadline;

            Executors.newSingleThreadExecutor().execute(() -> {
                goalDao.insert(g);
                loadGoals();
            });
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showAddMoneyDialog(GoalEntity goal) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Пополнить цель: " + goal.name);

        final EditText etAmount = new EditText(this);
        etAmount.setHint("Сколько добавить");
        etAmount.setInputType(
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);
        layout.addView(etAmount);

        builder.setView(layout);

        builder.setPositiveButton("Пополнить", (dialog, which) -> {
            String amountStr = etAmount.getText().toString().trim();
            if (amountStr.isEmpty()) return;

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Некорректная сумма", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                goalDao.addToGoal(goal.id, amount);
                loadGoals();
            });
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showDeleteGoalDialog(GoalEntity goal) {
        String message = "Удалить цель?\n\n" +
                "Название: " + goal.name + "\n" +
                "Накоплено: " + goal.savedAmount + " / " + goal.targetAmount;

        new AlertDialog.Builder(this)
                .setTitle("Удаление цели")
                .setMessage(message)
                .setPositiveButton("Удалить", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        goalDao.delete(goal);
                        loadGoals();
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}
