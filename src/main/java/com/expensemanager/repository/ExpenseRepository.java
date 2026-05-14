package com.expensemanager.repository;

import com.expensemanager.model.Expense;
import com.expensemanager.util.DataSerializer;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class ExpenseRepository {
    private static final String FILE_NAME = "expenses.dat";
    private List<Expense> expenses;
    private final DataSerializer<Expense> serializer;

    public ExpenseRepository() {
        this.serializer = new DataSerializer<>(FILE_NAME, Expense.class);
        this.expenses = serializer.loadAll();
    }

    public void save(Expense expense) {
        expenses.removeIf(e -> e.getId().equals(expense.getId()));
        expenses.add(expense);
        persist();
    }

    public void delete(String id) {
        expenses.removeIf(e -> e.getId().equals(id));
        persist();
    }

    public Optional<Expense> findById(String id) {
        return expenses.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    public List<Expense> findAll() {
        return Collections.unmodifiableList(expenses);
    }

    public List<Expense> findByCategory(Expense.Category category) {
        return expenses.stream()
                .filter(e -> e.getCategory() == category)
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<Expense> findByDateRange(LocalDate start, LocalDate end) {
        return expenses.stream()
                .filter(e -> !e.getDate().isBefore(start) && !e.getDate().isAfter(end))
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<Expense> findByYearMonth(YearMonth yearMonth) {
        return findByDateRange(yearMonth.atDay(1), yearMonth.atEndOfMonth());
    }

    public List<Expense> findByPaymentMethod(Expense.PaymentMethod method) {
        return expenses.stream()
                .filter(e -> e.getPaymentMethod() == method)
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<Expense> searchByDescription(String query) {
        String lowerQuery = query.toLowerCase();
        return expenses.stream()
                .filter(e -> e.getDescription() != null &&
                        e.getDescription().toLowerCase().contains(lowerQuery))
                .sorted(Comparator.comparing(Expense::getDate).reversed())
                .collect(Collectors.toList());
    }

    public double sumByYearMonth(YearMonth yearMonth) {
        return findByYearMonth(yearMonth).stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public double sumByCategory(Expense.Category category, YearMonth yearMonth) {
        return findByYearMonth(yearMonth).stream()
                .filter(e -> e.getCategory() == category)
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public Map<Expense.Category, Double> sumGroupedByCategory(YearMonth yearMonth) {
        return findByYearMonth(yearMonth).stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    public Map<String, Double> sumGroupedByMonth(int year) {
        return expenses.stream()
                .filter(e -> e.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        e -> String.format("%02d/%d", e.getDate().getMonthValue(), e.getDate().getYear()),
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    public List<Expense> findTopExpenses(YearMonth yearMonth, int limit) {
        return findByYearMonth(yearMonth).stream()
                .sorted(Comparator.comparingDouble(Expense::getAmount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public int count() {
        return expenses.size();
    }

    private void persist() {
        serializer.saveAll(expenses);
    }
}
