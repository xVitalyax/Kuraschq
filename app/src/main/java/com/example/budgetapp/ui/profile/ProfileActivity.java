package com.example.budgetapp.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.GoalDao;
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.db.UserDao;
import com.example.budgetapp.data.model.UserEntity;
import com.example.budgetapp.ui.auth.LoginActivity;
import com.example.budgetapp.ui.calendar.CalendarActivity;
import com.example.budgetapp.ui.export.ExportActivity;
import com.example.budgetapp.ui.goals.GoalsActivity;
import com.example.budgetapp.ui.main.MainActivity;
import com.example.budgetapp.ui.tips.TipsActivity;
import com.example.budgetapp.util.Prefs;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvBudgetInfo;
    private TextView tvAbout;
    private Button btnLogout;
    private Button btnTips;
    private Button btnEditProfile;
    private Button btnQuickSettings;
    private Button btnSetPin;
    private Button btnClearData;
    private Switch switchTheme;

    private UserDao userDao;
    private TransactionDao transactionDao;
    private GoalDao goalDao;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        AppDatabase db = AppDatabase.getInstance(this);
        userDao = db.userDao();
        transactionDao = db.transactionDao();
        goalDao = db.goalDao();
        prefs = new Prefs(this);

        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvBudgetInfo = findViewById(R.id.tvBudgetInfo);
        tvAbout = findViewById(R.id.tvAbout);
        btnLogout = findViewById(R.id.btnLogout);
        btnTips = findViewById(R.id.btnTips);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnQuickSettings = findViewById(R.id.btnQuickSettings);
        btnSetPin = findViewById(R.id.btnSetPin);
        btnClearData = findViewById(R.id.btnClearData);
        switchTheme = findViewById(R.id.switchTheme);

        long userId = prefs.getCurrentUserId();
        if (userId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        loadUserAndBudget(userId);

        switchTheme.setChecked(prefs.isDarkThemeEnabled());
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.setDarkThemeEnabled(isChecked);
            recreate();
        });

        btnEditProfile.setOnClickListener(v -> showEditProfileDialog(userId));

        btnQuickSettings.setOnClickListener(v -> showQuickSettingsDialog());

        btnSetPin.setOnClickListener(v -> showSetPinDialog());

        btnClearData.setOnClickListener(v -> showClearDataDialog());

        btnTips.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, TipsActivity.class))
        );

        btnLogout.setOnClickListener(v -> {
            prefs.logout();
            Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        String appName = getString(R.string.app_name);
        String appId = getPackageName();
        String version = "2.0";

        String aboutText = String.format(
                Locale.getDefault(),
                "О приложении:\n" +
                        "Название: %s\n" +
                        "Версия: %s\n" +
                        "Пакет: %s\n\n" +
                        "Приложение для учёта личного бюджета с целями, календарём и экспортом в CSV.",
                appName,
                version,
                appId
        );
        tvAbout.setText(aboutText);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_goals) {
                startActivity(new Intent(ProfileActivity.this, GoalsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(ProfileActivity.this, CalendarActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_export) {
                startActivity(new Intent(ProfileActivity.this, ExportActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                return true;
            }

            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_profile);
    }

    private void loadUserAndBudget(long userId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            UserEntity user = userDao.getById(userId);
            final String emailText;
            final String nameText;

            if (user == null) {
                emailText = "email неизвестен";
                nameText = "Пользователь";
            } else {
                emailText = user.email;
                nameText = (user.name != null && !user.name.isEmpty())
                        ? user.name
                        : "Без имени";
            }

            final double monthlyBudget = prefs.getMonthlyBudget();
            final String currency = prefs.getCurrency();
            final String budgetInfo = String.format(
                    Locale.getDefault(),
                    "Месячный бюджет: %.2f %s",
                    monthlyBudget,
                    currency
            );

            runOnUiThread(() -> {
                tvEmail.setText(emailText);
                tvName.setText(nameText);
                tvBudgetInfo.setText(budgetInfo);
            });
        });
    }

    private void showEditProfileDialog(long userId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Редактировать профиль");

        final EditText etName = new EditText(this);
        etName.setHint("Имя");

        Executors.newSingleThreadExecutor().execute(() -> {
            UserEntity user = userDao.getById(userId);
            final String currentName = (user != null && user.name != null) ? user.name : "";
            runOnUiThread(() -> etName.setText(currentName));
        });

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);
        layout.addView(etName);
        builder.setView(layout);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            Executors.newSingleThreadExecutor().execute(() -> {
                UserEntity user = userDao.getById(userId);
                if (user != null) {
                    user.name = newName;
                    userDao.update(user);
                }
                loadUserAndBudget(userId);
            });
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showQuickSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Бюджет и валюта");

        final EditText etBudget = new EditText(this);
        etBudget.setHint("Месячный бюджет");
        etBudget.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etBudget.setText(String.format(Locale.getDefault(), "%.2f", prefs.getMonthlyBudget()));

        final EditText etCurrency = new EditText(this);
        etCurrency.setHint("Валюта (₽, $, €...)");
        etCurrency.setText(prefs.getCurrency());

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);
        layout.addView(etBudget);
        layout.addView(etCurrency);

        builder.setView(layout);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String budgetStr = etBudget.getText().toString().trim();
            String currency = etCurrency.getText().toString().trim();

            if (budgetStr.isEmpty() || currency.isEmpty()) {
                Toast.makeText(this, "Заполни оба поля", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double budget = Double.parseDouble(budgetStr);
                prefs.setMonthlyBudget(budget);
                prefs.setCurrency(currency);
                loadUserAndBudget(prefs.getCurrentUserId());
                Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Некорректная сумма", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showSetPinDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Установить / изменить PIN");

        final EditText etPin = new EditText(this);
        etPin.setHint("Новый PIN (4–6 цифр)");
        etPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);
        layout.addView(etPin);
        builder.setView(layout);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String pin = etPin.getText().toString().trim();
            if (pin.length() < 4 || pin.length() > 6) {
                Toast.makeText(this, "PIN должен быть 4–6 цифр", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.setPin(pin);
            Toast.makeText(this, "PIN сохранён", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showClearDataDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Очистить данные")
                .setMessage("Удалить все операции и цели? Это действие нельзя отменить.")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        long userId = prefs.getCurrentUserId();
                        transactionDao.deleteAllByUser(userId);
                        goalDao.deleteAllByUser(userId);
                        runOnUiThread(() ->
                                Toast.makeText(this, "Данные очищены", Toast.LENGTH_SHORT).show()
                        );
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}
