package com.expensemanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import java.io.Serializable;

public class Income implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String description;
    private double amount;
    private IncomeCategory category;
    private LocalDate date;
    private LocalDateTime createdAt;
    private boolean recurring;
    private Expense.RecurrenceType recurrenceType;
    private String notes;

    public enum IncomeCategory {
        SALARIO("💼 Salário"),
        FREELANCE("💻 Freelance"),
        INVESTIMENTO("📈 Investimento"),
        ALUGUEL("🏠 Aluguel"),
        PRESENTE("🎁 Presente"),
        OUTROS("📦 Outros");

        private final String displayName;

        IncomeCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }

        @Override
        public String toString() { return displayName; }
    }

    public Income() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.date = LocalDate.now();
    }

    public Income(String description, double amount, IncomeCategory category) {
        this();
        this.description = description;
        this.amount = amount;
        this.category = category;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public IncomeCategory getCategory() { return category; }
    public void setCategory(IncomeCategory category) { this.category = category; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isRecurring() { return recurring; }
    public void setRecurring(boolean recurring) { this.recurring = recurring; }

    public Expense.RecurrenceType getRecurrenceType() { return recurrenceType; }
    public void setRecurrenceType(Expense.RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
