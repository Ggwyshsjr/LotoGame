package com.example.myapplication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BarrelManager {
    private List<Integer> barrels;
    private List<Integer> drawnBarrels;
    private int currentBarrel;

    public BarrelManager() {
        barrels = new ArrayList<>();
        drawnBarrels = new ArrayList<>();

        // Создаем 90 бочонков
        for (int i = 1; i <= 90; i++) {
            barrels.add(i);
        }

        // Перемешиваем
        Collections.shuffle(barrels);
        currentBarrel = -1;
    }

    public BarrelManager(List<Integer> savedBarrels, List<Integer> savedDrawn) {
        barrels = new ArrayList<>(savedBarrels);
        drawnBarrels = new ArrayList<>(savedDrawn);
        currentBarrel = drawnBarrels.isEmpty() ? -1 : drawnBarrels.get(drawnBarrels.size() - 1);
    }

    public int drawNextBarrel() {
        if (barrels.isEmpty()) {
            return -1;
        }

        currentBarrel = barrels.remove(0);
        drawnBarrels.add(currentBarrel);
        return currentBarrel;
    }

    public int getCurrentBarrel() {
        return currentBarrel;
    }

    public List<Integer> getDrawnBarrels() {
        return new ArrayList<>(drawnBarrels);
    }

    public List<Integer> getRemainingBarrels() {
        return new ArrayList<>(barrels);
    }

    public int getRemainingCount() {
        return barrels.size();
    }

    public int getDrawnCount() {
        return drawnBarrels.size();
    }

    public String getBarrelsAsString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Выпавшие номера: ");

        for (int i = 0; i < drawnBarrels.size(); i++) {
            sb.append(drawnBarrels.get(i));
            if (i < drawnBarrels.size() - 1) {
                sb.append(", ");
            }
            if ((i + 1) % 10 == 0) {
                sb.append("\n");
            }
        }

        return sb.toString();
    }

    public String getCurrentStatus() {
        return "Выпало: " + getDrawnCount() + " | Осталось: " + getRemainingCount();
    }
}