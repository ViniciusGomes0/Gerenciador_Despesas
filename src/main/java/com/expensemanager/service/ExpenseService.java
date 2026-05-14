package com.expensemanager.service;

import com.expensemanager.model.Budget;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.repository.BudgetRepository;
import com.expensemanager.repository.ExpenseRepository;
import com.expensemanager.repository.IncomeRepository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final IncomeRepository incomeRepository;

    public ExpenseService() {
        this.expenseRepository = new ExpenseRepository();
        this.budgetRepository = new BudgetRepository();
        this.incomeRepository = new IncomeRepository();
    }

    // ==================== EXPENSE OPERATIONS ====================

    public Expense addExpense(String description, double amount, Expense.Category category,
                              Expense.PaymentMethod paymentMethod, LocalDate date, String notes) {
        if (description == null || description.trim().isEmpty()) throw new IllegalArgumentException("Descrição é obrigatória.");
        if (amount <= 0) throw new IllegalArgumentException("Valor deve ser maior que zero.");
        if (category == null) throw new IllegalArgumentException("Categoria é obrigatória.");

        Expense expense = new Expense(description, amount, category, paymentMethod);
        expense.setDate(date != null ? date : LocalDate.now());
        expense.setNotes(notes);
        expenseRepository.save(expense);
        return expense;
    }

    public Expense updateExpense(String id, String description, double amount,
                                  Expense.Category category, Expense.PaymentMethod paymentMethod,
                                  LocalDate date, String notes) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Despesa não encontrada: " + id));

        if (description != null && !description.trim().isEmpty()) expense.setDescription(description);
        if (amount > 0) expense.setAmount(amount);
        if (category != null) expense.setCategory(category);
        if (paymentMethod != null) expense.setPaymentMethod(paymentMethod);
        if (date != null) expense.setDate(date);
        expense.setNotes(notes);

        expenseRepository.save(expense);
        return expense;
    }

    public void deleteExpense(String id) {
        expenseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Despesa não encontrada: " + id));
        expenseRepository.delete(id);
    }

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public List<Expense> getExpensesByMonth(YearMonth yearMonth) {
        return expenseRepository.findByYearMonth(yearMonth);
    }

    public List<Expense> searchExpenses(String query) {
        return expenseRepository.searchByDescription(query);
    }

    public List<Expense> getExpensesByDateRange(LocalDate start, LocalDate end) {
        return expenseRepository.findByDateRange(start, end);
    }

    public List<Expense> getTopExpenses(YearMonth yearMonth, int limit) {
        return expenseRepository.findTopExpenses(yearMonth, limit);
    }

    // ==================== INCOME OPERATIONS ====================

    public Income addIncome(String description, double amount, Income.IncomeCategory category, LocalDate date, String notes) {
        if (description == null || description.trim().isEmpty()) throw new IllegalArgumentException("Descrição é obrigatória.");
        if (amount <= 0) throw new IllegalArgumentException("Valor deve ser maior que zero.");

        Income income = new Income(description, amount, category);
        income.setDate(date != null ? date : LocalDate.now());
        income.setNotes(notes);
        incomeRepository.save(income);
        return income;
    }

    public void deleteIncome(String id) {
        incomeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Receita não encontrada: " + id));
        incomeRepository.delete(id);
    }

    public List<Income> getIncomesByMonth(YearMonth yearMonth) {
        return incomeRepository.findByYearMonth(yearMonth);
    }

    // ==================== BUDGET OPERATIONS ====================

    public Budget setBudget(Expense.Category category, double limitAmount, YearMonth yearMonth) {
        if (limitAmount <= 0) throw new IllegalArgumentException("Limite deve ser maior que zero.");

        Budget budget = budgetRepository.findByCategoryAndMonth(category, yearMonth)
                .orElse(new Budget(category, limitAmount, yearMonth));
        budget.setCategory(category);
        budget.setLimitAmount(limitAmount);
        budget.setYearMonth(yearMonth);
        budgetRepository.save(budget);
        return budget;
    }

    public void deleteBudget(String id) {
        budgetRepository.delete(id);
    }

    public List<Budget> getBudgetsByMonth(YearMonth yearMonth) {
        return budgetRepository.findByYearMonth(yearMonth);
    }

    public Map<Expense.Category, BudgetStatus> getBudgetStatus(YearMonth yearMonth) {
        List<Budget> budgets = budgetRepository.findByYearMonth(yearMonth);
        Map<Expense.Category, Double> spent = expenseRepository.sumGroupedByCategory(yearMonth);

        Map<Expense.Category, BudgetStatus> status = new LinkedHashMap<>();
        for (Budget budget : budgets) {
            double spentAmount = spent.getOrDefault(budget.getCategory(), 0.0);
            status.put(budget.getCategory(), new BudgetStatus(budget, spentAmount));
        }
        return status;
    }

    // ==================== SUMMARY ====================

    public MonthlySummary getMonthlySummary(YearMonth yearMonth) {
        double totalExpenses = expenseRepository.sumByYearMonth(yearMonth);
        double totalIncome = incomeRepository.sumByYearMonth(yearMonth);
        Map<Expense.Category, Double> byCategory = expenseRepository.sumGroupedByCategory(yearMonth);
        List<Expense> topExpenses = expenseRepository.findTopExpenses(yearMonth, 5);
        Map<Expense.Category, BudgetStatus> budgetStatus = getBudgetStatus(yearMonth);

        return new MonthlySummary(yearMonth, totalExpenses, totalIncome, byCategory, topExpenses, budgetStatus);
    }

    public Map<String, Double> getMonthlyExpenseTrend(int year) {
        return expenseRepository.sumGroupedByMonth(year);
    }

    public Map<String, Double> getMonthlyIncomeTrend(int year) {
        return incomeRepository.sumGroupedByMonth(year);
    }

    // ==================== INNER CLASSES ====================

    public static class BudgetStatus {
        private final Budget budget;
        private final double spent;

        public BudgetStatus(Budget budget, double spent) {
            this.budget = budget;
            this.spent = spent;
        }

        public Budget getBudget() { return budget; }
        public double getSpent() { return spent; }
        public double getRemaining() { return budget.getLimitAmount() - spent; }
        public double getPercentage() {
            return budget.getLimitAmount() == 0 ? 0 : (spent / budget.getLimitAmount()) * 100;
        }
        public boolean isOverBudget() { return spent > budget.getLimitAmount(); }

        public String getStatusIcon() {
            double pct = getPercentage();
            if (pct >= 100) return "🔴";
            if (pct >= 80) return "🟡";
            return "🟢";
        }
    }

    public static class MonthlySummary {
        private final YearMonth yearMonth;
        private final double totalExpenses;
        private final double totalIncome;
        private final Map<Expense.Category, Double> byCategory;
        private final List<Expense> topExpenses;
        private final Map<Expense.Category, BudgetStatus> budgetStatus;

        public MonthlySummary(YearMonth yearMonth, double totalExpenses, double totalIncome,
                               Map<Expense.Category, Double> byCategory, List<Expense> topExpenses,
                               Map<Expense.Category, BudgetStatus> budgetStatus) {
            this.yearMonth = yearMonth;
            this.totalExpenses = totalExpenses;
            this.totalIncome = totalIncome;
            this.byCategory = byCategory;
            this.topExpenses = topExpenses;
            this.budgetStatus = budgetStatus;
        }

        public YearMonth getYearMonth() { return yearMonth; }
        public double getTotalExpenses() { return totalExpenses; }
        public double getTotalIncome() { return totalIncome; }
        public double getBalance() { return totalIncome - totalExpenses; }
        public Map<Expense.Category, Double> getByCategory() { return byCategory; }
        public List<Expense> getTopExpenses() { return topExpenses; }
        public Map<Expense.Category, BudgetStatus> getBudgetStatus() { return budgetStatus; }
    }
}
