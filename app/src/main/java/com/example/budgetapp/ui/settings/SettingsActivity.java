package com.example.budgetapp.ui.settings;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.SettingsDao;
import com.example.budgetapp.data.model.SettingsEntity;

import java.util.concurrent.Executors;

public class SettingsActivity extends AppCompatActivity {

    private SettingsDao settingsDao;

    private EditText etMonthlyBudget;
    private EditText etCurrency;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        settingsDao = AppDatabase.getInstance(this).settingsDao();

        etMonthlyBudget = findViewById(R.id.etMonthlyBudget);
        etCurrency = findViewById(R.id.etCurrency);
        btnSave = findViewById(R.id.btnSaveSettings);

        loadSettingsFromDb();

        btnSave.setOnClickListener(v -> saveSettingsToDb());
    }

    private void loadSettingsFromDb() {
        Executors.newSingleThreadExecutor().execute(() -> {
            SettingsEntity s = settingsDao.getSettings();
            if (s == null) {
                s = new SettingsEntity();
                s.id = 1;
                s.monthlyBudget = 0;
                s.currency = "₽";
                settingsDao.save(s);
            }

            SettingsEntity finalS = s;
            runOnUiThread(() -> {
                etMonthlyBudget.setText(String.valueOf(finalS.monthlyBudget));
                etCurrency.setText(finalS.currency);
            });
        });
    }

    private void saveSettingsToDb() {
        String budgetStr = etMonthlyBudget.getText().toString().trim();
        String currency = etCurrency.getText().toString().trim();

        if (TextUtils.isEmpty(budgetStr) || TextUtils.isEmpty(currency)) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        double budget;
        try {
            budget = Double.parseDouble(budgetStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректная сумма", Toast.LENGTH_SHORT).show();
            return;
        }

        final double budgetFinal = budget;
        final String currencyFinal = currency;

        Executors.newSingleThreadExecutor().execute(() -> {
            SettingsEntity s = new SettingsEntity();
            s.id = 1;
            s.monthlyBudget = budgetFinal;
            s.currency = currencyFinal;
            settingsDao.save(s);

            runOnUiThread(() -> {
                Toast.makeText(this, "Сохранено ✅", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            });
        });
    }
}
