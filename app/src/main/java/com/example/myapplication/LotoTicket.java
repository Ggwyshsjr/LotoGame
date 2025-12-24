package com.example.myapplication;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class LotoTicket {
    private int[][] numbers; // 3 строки по 9 столбцов
    private boolean[][] marked; // Отмеченные числа
    private int ticketId;

    public LotoTicket(int ticketId) {
        this.ticketId = ticketId;
        numbers = new int[3][9];
        marked = new boolean[3][9];
        generateTicket();
    }

    private void generateTicket() {
        // Генерируем 15 уникальных чисел от 1 до 90
        List<Integer> allNumbers = new ArrayList<>();
        for (int i = 1; i <= 90; i++) {
            allNumbers.add(i);
        }
        Collections.shuffle(allNumbers);

        // Берем первые 15 чисел
        List<Integer> ticketNumbers = allNumbers.subList(0, 15);
        Collections.sort(ticketNumbers);

        // Распределяем числа по строкам
        // В каждой строке должно быть 5 чисел, в каждом столбце 1-3 числа

        // Сначала заполняем по одному числу в каждую строку для каждого столбца
        int[][] columnCount = new int[9][3]; // Сколько чисел уже в столбце для каждой строки

        // Распределяем числа
        for (int num : ticketNumbers) {
            int column = (num - 1) / 10; // Определяем столбец (0-8)
            if (column == 8) column = 7; // Числа 80-90 идут в последний столбец

            // Находим строку с наименьшим количеством чисел в этом столбце
            int row = -1;
            int minCount = Integer.MAX_VALUE;

            for (int r = 0; r < 3; r++) {
                if (numbers[r][column] == 0 && columnCount[column][r] < minCount) {
                    // Проверяем, что в строке еще меньше 5 чисел
                    int rowCount = countNumbersInRow(r);
                    if (rowCount < 5) {
                        minCount = columnCount[column][r];
                        row = r;
                    }
                }
            }

            if (row != -1) {
                numbers[row][column] = num;
                columnCount[column][row]++;
            }
        }

        // Заполняем пустые ячейки нулями
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                if (numbers[row][col] == 0) {
                    numbers[row][col] = -1; // Пустая ячейка
                }
            }
        }
    }

    private int countNumbersInRow(int row) {
        int count = 0;
        for (int col = 0; col < 9; col++) {
            if (numbers[row][col] > 0) {
                count++;
            }
        }
        return count;
    }

    public boolean markNumber(int number) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                if (numbers[row][col] == number && !marked[row][col]) {
                    marked[row][col] = true;
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isNumberMarked(int number) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                if (numbers[row][col] == number && marked[row][col]) {
                    return true;
                }
            }
        }
        return false;
    }

    public int checkWin() {
        // 1 - Квартира (первая строка)
        // 2 - Дом (две строки)
        // 3 - Лото (весь билет)

        boolean row1Complete = true;
        boolean row2Complete = true;
        boolean row3Complete = true;
        boolean allComplete = true;

        // Проверяем первую строку
        for (int col = 0; col < 9; col++) {
            if (numbers[0][col] > 0 && !marked[0][col]) {
                row1Complete = false;
                break;
            }
        }

        // Проверяем вторую строку
        for (int col = 0; col < 9; col++) {
            if (numbers[1][col] > 0 && !marked[1][col]) {
                row2Complete = false;
                break;
            }
        }

        // Проверяем третью строку
        for (int col = 0; col < 9; col++) {
            if (numbers[2][col] > 0 && !marked[2][col]) {
                row3Complete = false;
                break;
            }
        }

        // Проверяем весь билет
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                if (numbers[row][col] > 0 && !marked[row][col]) {
                    allComplete = false;
                    break;
                }
            }
            if (!allComplete) break;
        }

        if (allComplete) return 3; // Лото
        if ((row1Complete && row2Complete) || (row1Complete && row3Complete) || (row2Complete && row3Complete)) {
            return 2; // Дом
        }
        if (row1Complete || row2Complete || row3Complete) {
            return 1; // Квартира
        }

        return 0; // Нет выигрыша
    }

    public int[][] getNumbers() {
        return numbers;
    }

    public boolean[][] getMarked() {
        return marked;
    }

    public int getMarkedCount() {
        int count = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                if (marked[row][col]) {
                    count++;
                }
            }
        }
        return count;
    }

    public String getTicketAsString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Билет №").append(ticketId).append("\n\n");

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int num = numbers[row][col];
                if (num == -1) {
                    sb.append("   ");
                } else {
                    if (marked[row][col]) {
                        sb.append("[").append(String.format("%2d", num)).append("]");
                    } else {
                        sb.append(" ").append(String.format("%2d", num)).append(" ");
                    }
                }
                sb.append(" ");
            }
            sb.append("\n");
        }

        return sb.toString();
    }
}