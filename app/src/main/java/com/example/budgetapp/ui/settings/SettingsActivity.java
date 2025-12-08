package com.example.budgetapp.ui.settings;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.util.Prefs;

public class SettingsActivity extends AppCompatActivity {

    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = new Prefs(this);

        EditText etMonthlyBudget = findViewById(R.id.etMonthlyBudget);
        EditText etCurrency = findViewById(R.id.etCurrency);
        Button btnSave = findViewById(R.id.btnSaveSettings);

        etMonthlyBudget.setText(String.valueOf(prefs.getMonthlyBudget()));
        etCurrency.setText(prefs.getCurrency());

        btnSave.setOnClickListener(v -> {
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
                Toast.makeText(this, "Некорректный бюджет", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.setMonthlyBudget(budget);
            prefs.setCurrency(currency);

            Toast.makeText(this, "Сохранено ✅", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });
    }
}
