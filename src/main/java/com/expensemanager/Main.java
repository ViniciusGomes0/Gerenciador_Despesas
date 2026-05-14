package com.expensemanager;

import com.expensemanager.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        // Enable ANSI colors on Windows
        System.setProperty("jansi.passthrough", "true");
        
        try {
            ConsoleUI ui = new ConsoleUI();
            ui.start();
        } catch (Exception e) {
            System.err.println("Erro fatal: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
