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

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private UserDao userDao;
    private Prefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        AppDatabase db = AppDatabase.getInstance(this);
        userDao = db.userDao();
        prefs = new Prefs(this);

        if (prefs.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGoRegister = findViewById(R.id.btnGoRegister);

        btnLogin.setOnClickListener(v -> doLogin());
        btnGoRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void doLogin() {
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Заполни email и пароль", Toast.LENGTH_SHORT).show();
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            UserEntity user = userDao.findByEmail(email);

            runOnUiThread(() -> {
                if (user == null) {
                    Toast.makeText(this, "Пользователь не найден", Toast.LENGTH_SHORT).show();
                } else if (!user.password.equals(password)) {
                    Toast.makeText(this, "Неверный пароль", Toast.LENGTH_SHORT).show();
                } else {

                    prefs.setCurrentUserId(user.id);
                    Toast.makeText(this, "Добро пожаловать, " +
                            (user.name != null ? user.name : "пользователь") + "!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            });
        });
    }
}
