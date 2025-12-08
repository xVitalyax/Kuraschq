package com.example.budgetapp.ui.add;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.TransactionDao;
import com.example.budgetapp.data.model.TransactionEntity;
import com.example.budgetapp.util.Prefs;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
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
    private TextView tvDate;

    private TransactionDao transactionDao;
    private Prefs prefs;

    private Date selectedDate;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        prefs = new Prefs(this);
        transactionDao = AppDatabase.getInstance(this).transactionDao();

        etAmount   = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        etNote     = findViewById(R.id.etNote);
        rgType     = findViewById(R.id.rgType);
        rbIncome   = findViewById(R.id.rbIncome);
        rbExpense  = findViewById(R.id.rbExpense);
        btnSave    = findViewById(R.id.btnSave);
        btnCancel  = findViewById(R.id.btnCancel);
        tvDate     = findViewById(R.id.tvDate);


        selectedDate = new Date();
        tvDate.setText(dateFormat.format(selectedDate));

        tvDate.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveTransaction());

        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void showDatePicker() {
        final Calendar cal = Calendar.getInstance();
        cal.setTime(selectedDate != null ? selectedDate : new Date());

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    cal.set(Calendar.YEAR, year);
                    cal.set(Calendar.MONTH, month);
                    cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);


                    cal.set(Calendar.HOUR_OF_DAY, 12);
                    cal.set(Calendar.MINUTE, 0);
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);

                    selectedDate = cal.getTime();
                    tvDate.setText(dateFormat.format(selectedDate));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        String category  = etCategory.getText().toString().trim();
        String note      = etNote.getText().toString().trim();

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

        if (selectedDate == null) {
            selectedDate = new Date();
        }

        TransactionEntity t = new TransactionEntity();
        t.userId = prefs.getCurrentUserId();
        t.amount   = amount;
        t.type     = type;
        t.category = category;
        t.note     = note;
        t.date     = selectedDate;

        Executors.newSingleThreadExecutor().execute(() -> {
            transactionDao.insert(t);

            runOnUiThread(() -> {
                Toast.makeText(AddTransactionActivity.this,
                        "Операция сохранена", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            });
        });
    }
}
