package com.expensemanager.repository;

import com.expensemanager.model.Income;
import com.expensemanager.util.DataSerializer;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class IncomeRepository {
    private static final String FILE_NAME = "incomes.dat";
    private List<Income> incomes;
    private final DataSerializer<Income> serializer;

    public IncomeRepository() {
        this.serializer = new DataSerializer<>(FILE_NAME, Income.class);
        this.incomes = serializer.loadAll();
    }

    public void save(Income income) {
        incomes.removeIf(i -> i.getId().equals(income.getId()));
        incomes.add(income);
        persist();
    }

    public void delete(String id) {
        incomes.removeIf(i -> i.getId().equals(id));
        persist();
    }

    public Optional<Income> findById(String id) {
        return incomes.stream().filter(i -> i.getId().equals(id)).findFirst();
    }

    public List<Income> findAll() {
        return Collections.unmodifiableList(incomes);
    }

    public List<Income> findByYearMonth(YearMonth yearMonth) {
        return incomes.stream()
                .filter(i -> YearMonth.from(i.getDate()).equals(yearMonth))
                .sorted(Comparator.comparing(Income::getDate).reversed())
                .collect(Collectors.toList());
    }

    public double sumByYearMonth(YearMonth yearMonth) {
        return findByYearMonth(yearMonth).stream()
                .mapToDouble(Income::getAmount)
                .sum();
    }

    public Map<String, Double> sumGroupedByMonth(int year) {
        return incomes.stream()
                .filter(i -> i.getDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        i -> String.format("%02d/%d", i.getDate().getMonthValue(), i.getDate().getYear()),
                        Collectors.summingDouble(Income::getAmount)
                ));
    }

    private void persist() {
        serializer.saveAll(incomes);
    }
}
