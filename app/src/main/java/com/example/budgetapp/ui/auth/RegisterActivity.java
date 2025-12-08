package com.example.budgetapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.data.db.AppDatabase;
import com.example.budgetapp.data.db.UserDao;
import com.example.budgetapp.data.model.UserEntity;
import com.example.budgetapp.ui.main.MainActivity;
import com.example.budgetapp.util.Prefs;

import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword, etName;
    private UserDao userDao;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        AppDatabase db = AppDatabase.getInstance(this);
        userDao = db.userDao();
        prefs = new Prefs(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etName = findViewById(R.id.etName);
        Button btnRegister = findViewById(R.id.btnRegister);
        Button btnGoLogin = findViewById(R.id.btnGoLogin);

        btnRegister.setOnClickListener(v -> doRegister());
        btnGoLogin.setOnClickListener(v -> {
            finish();
        });
    }

    private void doRegister() {
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();
        final String name = etName.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Email и пароль обязательны", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            UserEntity exists = userDao.findByEmail(email);
            if (exists != null) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Такой email уже зарегистрирован", Toast.LENGTH_SHORT).show()
                );
                return;
            }

            UserEntity user = new UserEntity();
            user.email = email;
            user.password = password;
            user.name = name.isEmpty() ? null : name;

            long id = userDao.insert(user);

            prefs.setCurrentUserId(id);

            runOnUiThread(() -> {
                Toast.makeText(this, "Регистрация успешна ✅", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                finish();
            });
        });
    }
}
