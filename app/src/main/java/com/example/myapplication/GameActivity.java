package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class GameActivity extends AppCompatActivity {

    private TextView tvCurrentBarrel, tvBarrelCount, tvBarrelNumber, tvTicket, tvDrawnNumbers;
    private Button btnNextBarrel, btnAutoMark, btnMarkNumber, btnCheckWin, btnSaveExit;

    private LotoTicket ticket;
    private BarrelManager barrelManager;
    private SharedPreferences preferences;
    private int movesCount = 0;
    private long startTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        preferences = getSharedPreferences("LotoPrefs", MODE_PRIVATE);

        // Инициализация UI
        initViews();

        // Создание или загрузка игры
        setupGame();

        // Обработчики событий
        setupListeners();

        // Начало отсчета времени
        startTime = System.currentTimeMillis();

        // Помечаем игру как активную
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("gameInProgress", true);
        editor.apply();
    }

    private void initViews() {
        tvCurrentBarrel = findViewById(R.id.tvCurrentBarrel);
        tvBarrelCount = findViewById(R.id.tvBarrelCount);
        tvBarrelNumber = findViewById(R.id.tvBarrelNumber);
        tvTicket = findViewById(R.id.tvTicket);
        tvDrawnNumbers = findViewById(R.id.tvDrawnNumbers);

        btnNextBarrel = findViewById(R.id.btnNextBarrel);
        btnAutoMark = findViewById(R.id.btnAutoMark);
        btnMarkNumber = findViewById(R.id.btnMarkNumber);
        btnCheckWin = findViewById(R.id.btnCheckWin);
        btnSaveExit = findViewById(R.id.btnSaveExit);
    }

    private void setupGame() {
        // Проверяем, есть ли сохраненная игра
        boolean hasSavedGame = preferences.contains("currentBarrels");

        if (hasSavedGame) {
            loadSavedGame();
        } else {
            startNewGame();
        }

        updateUI();
    }

    private void startNewGame() {
        // Создаем новый билет
        ticket = new LotoTicket(1);

        // Создаем новый набор бочонков
        barrelManager = new BarrelManager();

        // Сбрасываем счетчик ходов
        movesCount = 0;
    }

    private void loadSavedGame() {
        try {
            // Загружаем бочонки
            String barrelsStr = preferences.getString("currentBarrels", "");
            String drawnStr = preferences.getString("drawnNumbers", "");

            List<Integer> barrels = stringToList(barrelsStr);
            List<Integer> drawn = stringToList(drawnStr);

            barrelManager = new BarrelManager(barrels, drawn);

            // Создаем билет (в реальной игре нужно было бы сохранять и билет)
            ticket = new LotoTicket(1);

            // Отмечаем выпавшие номера в билете
            for (int num : drawn) {
                ticket.markNumber(num);
            }

            movesCount = preferences.getInt("movesCount", 0);

        } catch (Exception e) {
            // Если что-то пошло не так, начинаем новую игру
            startNewGame();
        }
    }

    private List<Integer> stringToList(String str) {
        List<Integer> list = new ArrayList<>();
        if (str.isEmpty()) return list;

        String[] parts = str.split(",");
        for (String part : parts) {
            try {
                list.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException e) {
                // Пропускаем нечисловые значения
            }
        }
        return list;
    }

    private String listToString(List<Integer> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i < list.size() - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

    private void setupListeners() {
        btnNextBarrel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawNextBarrel();
            }
        });

        btnAutoMark.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                autoMarkCurrentNumber();
            }
        });

        btnMarkNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                markCurrentNumber();
            }
        });

        btnCheckWin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkForWin();
            }
        });

        btnSaveExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAndExit();
            }
        });
    }

    private void drawNextBarrel() {
        int barrel = barrelManager.drawNextBarrel();

        if (barrel == -1) {
            Toast.makeText(this, "Все бочонки вытащены!", Toast.LENGTH_SHORT).show();
            return;
        }

        movesCount++;
        updateUI();

        // Анимация появления номера
        tvBarrelNumber.setText("?");

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                tvBarrelNumber.setText(String.valueOf(barrel));
                tvBarrelNumber.setTextSize(72);

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        tvBarrelNumber.setTextSize(48);
                    }
                }, 500);

                // Проверяем, есть ли этот номер в билете
                if (ticket.isNumberMarked(barrel)) {
                    Toast.makeText(GameActivity.this,
                            "Этот номер уже отмечен!", Toast.LENGTH_SHORT).show();
                } else if (ticket.markNumber(barrel)) {
                    Toast.makeText(GameActivity.this,
                            "Номер " + barrel + " есть в билете!", Toast.LENGTH_SHORT).show();
                    updateTicketDisplay();
                    checkForWin();
                } else {
                    Toast.makeText(GameActivity.this,
                            "Номера " + barrel + " нет в билете", Toast.LENGTH_SHORT).show();
                }
            }
        }, 500);
    }

    private void autoMarkCurrentNumber() {
        int currentBarrel = barrelManager.getCurrentBarrel();
        if (currentBarrel == -1) {
            Toast.makeText(this, "Сначала достаньте бочонок", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ticket.markNumber(currentBarrel)) {
            Toast.makeText(this, "Номер " + currentBarrel + " отмечен", Toast.LENGTH_SHORT).show();
            updateTicketDisplay();
            checkForWin();
        } else {
            Toast.makeText(this, "Номера " + currentBarrel + " нет в билете", Toast.LENGTH_SHORT).show();
        }
    }

    private void markCurrentNumber() {
        int currentBarrel = barrelManager.getCurrentBarrel();
        if (currentBarrel == -1) {
            Toast.makeText(this, "Сначала достаньте бочонок", Toast.LENGTH_SHORT).show();
            return;
        }

        // В реальной игре здесь мог бы быть диалог для выбора числа
        // Но для простоты отметим текущий бочонок
        if (ticket.markNumber(currentBarrel)) {
            Toast.makeText(this, "Номер " + currentBarrel + " отмечен", Toast.LENGTH_SHORT).show();
            updateTicketDisplay();
            checkForWin();
        } else {
            Toast.makeText(this, "Номера " + currentBarrel + " нет в билете", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkForWin() {
        int winType = ticket.checkWin();

        if (winType > 0) {
            long endTime = System.currentTimeMillis();
            long gameTime = (endTime - startTime) / 1000; // в секундах

            String winMessage = "";
            switch (winType) {
                case 1:
                    winMessage = "КВАРТИРА! Вы заполнили одну строку!";
                    break;
                case 2:
                    winMessage = "ДОМ! Вы заполнили две строки!";
                    break;
                case 3:
                    winMessage = "ЛОТО! Вы заполнили весь билет! ПОБЕДА!";
                    updateStats(gameTime);
                    break;
            }

            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Поздравляем!")
                    .setMessage(winMessage + "\n\nХодов: " + movesCount +
                            "\nВремя: " + gameTime + " сек")
                    .setPositiveButton("Новая игра", (dialog, which) -> {
                        startNewGame();
                        updateUI();
                        startTime = System.currentTimeMillis();
                    })
                    .setNegativeButton("Выход", (dialog, which) -> {
                        saveAndExit();
                    })
                    .setCancelable(false)
                    .show();
        }
    }

    private void updateStats(long gameTime) {
        SharedPreferences.Editor editor = preferences.edit();

        // Обновляем общую статистику
        int totalGames = preferences.getInt("totalGames", 0);
        int wins = preferences.getInt("wins", 0);

        editor.putInt("totalGames", totalGames + 1);
        editor.putInt("wins", wins + 1);

        // Обновляем лучшее время
        int bestTime = preferences.getInt("bestTime", 0);
        if (bestTime == 0 || gameTime < bestTime) {
            editor.putInt("bestTime", (int) gameTime);
        }

        // Обновляем самую быструю победу
        int fastestWin = preferences.getInt("fastestWin", 0);
        if (fastestWin == 0 || movesCount < fastestWin) {
            editor.putInt("fastestWin", movesCount);
        }

        editor.apply();
    }

    private void saveAndExit() {
        // Сохраняем состояние игры
        SharedPreferences.Editor editor = preferences.edit();

        // Сохраняем бочонки
        List<Integer> barrels = barrelManager.getRemainingBarrels();
        List<Integer> drawn = barrelManager.getDrawnBarrels();

        editor.putString("currentBarrels", listToString(barrels));
        editor.putString("drawnNumbers", listToString(drawn));
        editor.putInt("movesCount", movesCount);
        editor.putBoolean("gameInProgress", true);

        editor.apply();

        // Возвращаемся в главное меню
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void updateUI() {
        // Обновляем информацию о бочонках
        tvCurrentBarrel.setText("Текущий: " +
                (barrelManager.getCurrentBarrel() == -1 ? "-" : barrelManager.getCurrentBarrel()));
        tvBarrelCount.setText(barrelManager.getDrawnCount() + "/90");

        // Обновляем отображение бочонка
        if (barrelManager.getCurrentBarrel() != -1) {
            tvBarrelNumber.setText(String.valueOf(barrelManager.getCurrentBarrel()));
        } else {
            tvBarrelNumber.setText("?");
        }

        // Обновляем билет
        updateTicketDisplay();

        // Обновляем список выпавших номеров
        updateDrawnNumbers();
    }

    private void updateTicketDisplay() {
        if (ticket != null) {
            tvTicket.setText(ticket.getTicketAsString());
        }
    }

    private void updateDrawnNumbers() {
        if (barrelManager != null) {
            tvDrawnNumbers.setText(barrelManager.getBarrelsAsString());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // При выходе сохраняем игру
        saveAndExit();
    }
}