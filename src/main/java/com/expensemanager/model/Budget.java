package com.expensemanager.model;

import java.time.YearMonth;
import java.util.UUID;

import java.io.Serializable;

public class Budget implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private Expense.Category category;
    private double limitAmount;
    private YearMonth yearMonth;
    private String notes;

    public Budget() {
        this.id = UUID.randomUUID().toString();
        this.yearMonth = YearMonth.now();
    }

    public Budget(Expense.Category category, double limitAmount, YearMonth yearMonth) {
        this();
        this.category = category;
        this.limitAmount = limitAmount;
        this.yearMonth = yearMonth;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Expense.Category getCategory() { return category; }
    public void setCategory(Expense.Category category) { this.category = category; }

    public double getLimitAmount() { return limitAmount; }
    public void setLimitAmount(double limitAmount) { this.limitAmount = limitAmount; }

    public YearMonth getYearMonth() { return yearMonth; }
    public void setYearMonth(YearMonth yearMonth) { this.yearMonth = yearMonth; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return String.format("Budget{category=%s, limit=%.2f, month=%s}", category, limitAmount, yearMonth);
    }
}
