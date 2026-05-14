package com.expensemanager.repository;

import com.expensemanager.model.Budget;
import com.expensemanager.model.Expense;
import com.expensemanager.util.DataSerializer;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class BudgetRepository {
    private static final String FILE_NAME = "budgets.dat";
    private List<Budget> budgets;
    private final DataSerializer<Budget> serializer;

    public BudgetRepository() {
        this.serializer = new DataSerializer<>(FILE_NAME, Budget.class);
        this.budgets = serializer.loadAll();
    }

    public void save(Budget budget) {
        budgets.removeIf(b -> b.getId().equals(budget.getId()));
        budgets.add(budget);
        persist();
    }

    public void delete(String id) {
        budgets.removeIf(b -> b.getId().equals(id));
        persist();
    }

    public Optional<Budget> findById(String id) {
        return budgets.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    public List<Budget> findAll() {
        return Collections.unmodifiableList(budgets);
    }

    public List<Budget> findByYearMonth(YearMonth yearMonth) {
        return budgets.stream()
                .filter(b -> b.getYearMonth().equals(yearMonth))
                .collect(Collectors.toList());
    }

    public Optional<Budget> findByCategoryAndMonth(Expense.Category category, YearMonth yearMonth) {
        return budgets.stream()
                .filter(b -> b.getCategory() == category && b.getYearMonth().equals(yearMonth))
                .findFirst();
    }

    public double totalBudgetForMonth(YearMonth yearMonth) {
        return findByYearMonth(yearMonth).stream()
                .mapToDouble(Budget::getLimitAmount)
                .sum();
    }

    private void persist() {
        serializer.saveAll(budgets);
    }
}
