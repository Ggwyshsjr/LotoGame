package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvStats, tvTotalGames;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences("LotoPrefs", MODE_PRIVATE);

        Button btnNewGame = findViewById(R.id.btnNewGame);
        Button btnContinueGame = findViewById(R.id.btnContinueGame);
        Button btnRules = findViewById(R.id.btnRules);
        Button btnStats = findViewById(R.id.btnStats);
        tvStats = findViewById(R.id.tvStats);
        tvTotalGames = findViewById(R.id.tvTotalGames);

        updateStats();

        btnNewGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startNewGame();
            }
        });

        btnContinueGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                continueGame();
            }
        });

        btnRules.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRules();
            }
        });

        btnStats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDetailedStats();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStats();
    }

    private void updateStats() {
        int wins = preferences.getInt("wins", 0);
        int totalGames = preferences.getInt("totalGames", 0);

        tvStats.setText("Побед: " + wins);
        tvTotalGames.setText("Игр: " + totalGames);
    }

    private void startNewGame() {
        // Сброс текущей игры
        SharedPreferences.Editor editor = preferences.edit();
        editor.remove("currentBarrels");
        editor.remove("drawnNumbers");
        editor.remove("gameInProgress");
        editor.apply();

        Intent intent = new Intent(this, GameActivity.class);
        startActivity(intent);
    }

    private void continueGame() {
        boolean gameInProgress = preferences.getBoolean("gameInProgress", false);

        if (gameInProgress) {
            Intent intent = new Intent(this, GameActivity.class);
            startActivity(intent);
        } else {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Нет активной игры")
                    .setMessage("Начните новую игру")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void showRules() {
        String rules = "Правила игры 'Русское Лото':\n\n" +
                "1. У каждого игрока есть билет с 15 числами от 1 до 90\n" +
                "2. Ведущий достает бочонки с номерами из мешка\n" +
                "3. Если номер есть в билете - зачеркните его\n" +
                "4. Цель: первым зачеркнуть все числа в билете\n\n" +
                "Виды выигрышей:\n" +
                "- Квартира (первая строка)\n" +
                "- Дом (две строки)\n" +
                "- Лото (весь билет)";

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Правила игры")
                .setMessage(rules)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showDetailedStats() {
        int wins = preferences.getInt("wins", 0);
        int totalGames = preferences.getInt("totalGames", 0);
        int bestTime = preferences.getInt("bestTime", 0);
        int fastestWin = preferences.getInt("fastestWin", 0);

        String stats = "Подробная статистика:\n\n" +
                "Всего игр: " + totalGames + "\n" +
                "Побед: " + wins + "\n" +
                "Процент побед: " + (totalGames > 0 ? (wins * 100 / totalGames) : 0) + "%\n" +
                (bestTime > 0 ? "Лучшее время: " + bestTime + " сек\n" : "") +
                (fastestWin > 0 ? "Самая быстрая победа: " + fastestWin + " ходов\n" : "");

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Статистика")
                .setMessage(stats)
                .setPositiveButton("OK", null)
                .show();
    }
}