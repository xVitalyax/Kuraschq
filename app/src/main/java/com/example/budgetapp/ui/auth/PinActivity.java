package com.example.budgetapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.ui.main.MainActivity;
import com.example.budgetapp.util.Prefs;

public class PinActivity extends AppCompatActivity {

    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);

        prefs = new Prefs(this);

        EditText etPin = findViewById(R.id.etPin);
        Button btnOk = findViewById(R.id.btnPinOk);

        etPin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);

        btnOk.setOnClickListener(v -> {
            String pin = etPin.getText().toString().trim();
            if (pin.isEmpty()) {
                Toast.makeText(this, "Введите PIN", Toast.LENGTH_SHORT).show();
                return;
            }

            if (prefs.checkPin(pin)) {
                prefs.setPinUnlocked(true);
                Toast.makeText(this, "Доступ разрешён", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(PinActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Неверный PIN", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
