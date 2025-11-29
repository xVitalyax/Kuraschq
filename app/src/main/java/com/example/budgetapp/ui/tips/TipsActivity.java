package com.example.budgetapp.ui.tips;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.budgetapp.R;
import com.example.budgetapp.ui.calendar.CalendarActivity;
import com.example.budgetapp.ui.export.ExportActivity;
import com.example.budgetapp.ui.goals.GoalsActivity;
import com.example.budgetapp.ui.main.MainActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Random;

public class TipsActivity extends AppCompatActivity {

    private TextView tvTip;
    private Button btnNext;

    private final String[] tips = new String[] {
            "Всегда плати сначала себе: откладывай хотя бы 10% дохода.",
            "Ведя учёт расходов, ты уже экономишь 10–20% просто за счёт осознанности.",
            "Сравнивай цены в разных магазинах, особенно на регулярные покупки.",
            "Не покупай на эмоциях – дай себе 24 часа, прежде чем взять дорогую вещь.",
            "Составляй список перед походом в магазин и старайся не отходить от него.",
            "Маленькие привычки (кофе/снэки) в сумме за месяц могут быть очень дорогими.",
            "Отдельная карта/счёт только для накоплений помогает не тратить запас.",
            "Проверяй подписки раз в месяц – часто платим за то, чем не пользуемся."
    };

    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tips);

        tvTip = findViewById(R.id.tvTip);
        btnNext = findViewById(R.id.btnNextTip);

        showRandomTip();

        btnNext.setOnClickListener(v -> showRandomTip());

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(TipsActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_goals) {
                startActivity(new Intent(TipsActivity.this, GoalsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_calendar) {
                startActivity(new Intent(TipsActivity.this, CalendarActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_export) {
                startActivity(new Intent(TipsActivity.this, ExportActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_tips) {
                return true;
            }

            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_tips);
    }

    private void showRandomTip() {
        int index = random.nextInt(tips.length);
        tvTip.setText(tips[index]);
    }
}
