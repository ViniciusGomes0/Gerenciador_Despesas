package com.expensemanager.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class CurrencyFormatter {
    private static final Locale BRAZIL = new Locale("pt", "BR");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(BRAZIL);

    private static String repeat(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMMM/yyyy", BRAZIL);

    public static String format(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }

    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMAT) : "-";
    }

    public static String formatMonth(LocalDate date) {
        return date != null ? date.format(MONTH_FORMAT) : "-";
    }

    public static String formatPercentage(double value, double total) {
        if (total == 0) return "0%";
        return String.format("%.1f%%", (value / total) * 100);
    }

    public static String formatBar(double value, double max, int width) {
        if (max == 0) return repeat("░", width);
        int filled = (int) Math.round((value / max) * width);
        filled = Math.min(filled, width);
        return repeat("█", filled) + repeat("░", width - filled);
    }

    public static String coloredAmount(double amount, boolean isExpense) {
        // ANSI colors
        String color = isExpense ? "\u001B[31m" : "\u001B[32m"; // red or green
        String reset = "\u001B[0m";
        String prefix = isExpense ? "-" : "+";
        return color + prefix + format(amount) + reset;
    }
}
