package com.example.budgetapp.ui.add;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.model.TransactionEntity;

import java.util.Date;
import java.util.concurrent.Executors;

public class AddTransactionActivity extends AppCompatActivity {

    private EditText etAmount;
    private EditText etCategory;
    private EditText etNote;
    private RadioGroup rgType;
    private RadioButton rbIncome;
    private RadioButton rbExpense;
    private Button btnSave;
    private Button btnCancel;

    private TransactionDao transactionDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        transactionDao = AppDatabase.getInstance(this).transactionDao();

        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        etNote = findViewById(R.id.etNote);
        rgType = findViewById(R.id.rgType);
        rbIncome = findViewById(R.id.rbIncome);
        rbExpense = findViewById(R.id.rbExpense);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        btnSave.setOnClickListener(v -> saveTransaction());

        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "Введите сумму", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректная сумма", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount <= 0) {
            Toast.makeText(this, "Сумма должна быть больше 0", Toast.LENGTH_SHORT).show();
            return;
        }

        String type;
        int checkedId = rgType.getCheckedRadioButtonId();
        if (checkedId == R.id.rbIncome) {
            type = "INCOME";
        } else {
            type = "EXPENSE";
        }

        if (TextUtils.isEmpty(category)) {
            category = "Без категории";
        }

        TransactionEntity t = new TransactionEntity();
        t.amount = amount;
        t.type = type;
        t.category = category;
        t.note = note;
        t.date = new Date();

        Executors.newSingleThreadExecutor().execute(() -> {
            transactionDao.insert(t);

            runOnUiThread(() -> {
                Toast.makeText(AddTransactionActivity.this, "Операция сохранена", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            });
        });
    }
}
