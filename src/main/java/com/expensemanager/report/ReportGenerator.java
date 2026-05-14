package com.expensemanager.report;

import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.service.ExpenseService;
import com.expensemanager.util.CurrencyFormatter;
import com.expensemanager.util.DataSerializer;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ReportGenerator {
    private static final String REPORTS_DIR = DataSerializer.getDataDir() + File.separator + "reports";

    public ReportGenerator() {
        try {
            Files.createDirectories(Paths.get(REPORTS_DIR));
        } catch (IOException e) {
            System.err.println("Erro ao criar diretório de relatórios: " + e.getMessage());
        }
    }

    private static String repeat(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }

    public String generateMonthlyTextReport(ExpenseService.MonthlySummary summary) {
        StringBuilder sb = new StringBuilder();
        String sep = repeat("═", 60);
        String sep2 = repeat("─", 60);

        sb.append("\n").append(sep).append("\n");
        sb.append(center("📊 RELATÓRIO MENSAL DE DESPESAS", 60)).append("\n");
        sb.append(center(formatYearMonth(summary.getYearMonth()), 60)).append("\n");
        sb.append(center("Gerado em: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), 60)).append("\n");
        sb.append(sep).append("\n\n");

        // Financial summary
        sb.append("💰 RESUMO FINANCEIRO\n").append(sep2).append("\n");
        sb.append(String.format("  %-30s %s\n", "Total de Receitas:", CurrencyFormatter.format(summary.getTotalIncome())));
        sb.append(String.format("  %-30s %s\n", "Total de Despesas:", CurrencyFormatter.format(summary.getTotalExpenses())));
        sb.append(sep2).append("\n");
        double balance = summary.getBalance();
        String balanceStr = (balance >= 0 ? "+ " : "- ") + CurrencyFormatter.format(Math.abs(balance));
        sb.append(String.format("  %-30s %s\n", "Saldo:", balanceStr));
        sb.append("\n");

        // By category
        if (!summary.getByCategory().isEmpty()) {
            sb.append("📂 DESPESAS POR CATEGORIA\n").append(sep2).append("\n");
            List<Map.Entry<Expense.Category, Double>> sorted = new ArrayList<>(summary.getByCategory().entrySet());
            sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
            for (Map.Entry<Expense.Category, Double> entry : sorted) {
                double pct = summary.getTotalExpenses() > 0
                        ? (entry.getValue() / summary.getTotalExpenses()) * 100 : 0;
                String bar = CurrencyFormatter.formatBar(entry.getValue(), summary.getTotalExpenses(), 20);
                sb.append(String.format("  %-22s %s %6.1f%% %s\n",
                        entry.getKey().getDisplayName(),
                        bar,
                        pct,
                        CurrencyFormatter.format(entry.getValue())));
            }
            sb.append("\n");
        }

        // Budget status
        if (!summary.getBudgetStatus().isEmpty()) {
            sb.append("🎯 STATUS DOS ORÇAMENTOS\n").append(sep2).append("\n");
            for (Map.Entry<Expense.Category, ExpenseService.BudgetStatus> entry : summary.getBudgetStatus().entrySet()) {
                ExpenseService.BudgetStatus bs = entry.getValue();
                sb.append(String.format("  %s %-20s Gasto: %-12s Limite: %-12s %.0f%%\n",
                        bs.getStatusIcon(),
                        entry.getKey().getDisplayName(),
                        CurrencyFormatter.format(bs.getSpent()),
                        CurrencyFormatter.format(bs.getBudget().getLimitAmount()),
                        bs.getPercentage()));
            }
            sb.append("\n");
        }

        // Top expenses
        if (!summary.getTopExpenses().isEmpty()) {
            sb.append("🏆 TOP 5 MAIORES DESPESAS\n").append(sep2).append("\n");
            int rank = 1;
            for (Expense e : summary.getTopExpenses()) {
                sb.append(String.format("  %d. %-28s %s  %s\n",
                        rank++,
                        truncate(e.getDescription(), 28),
                        CurrencyFormatter.format(e.getAmount()),
                        e.getCategory().getDisplayName()));
            }
            sb.append("\n");
        }

        sb.append(sep).append("\n");
        return sb.toString();
    }

    public String saveReportToFile(ExpenseService.MonthlySummary summary) throws IOException {
        String content = generateMonthlyTextReport(summary);
        String fileName = String.format("relatorio_%d_%02d.txt",
                summary.getYearMonth().getYear(),
                summary.getYearMonth().getMonthValue());
        Path filePath = Paths.get(REPORTS_DIR, fileName);
        Files.write(filePath, content.getBytes(StandardCharsets.UTF_8));
        return filePath.toString();
    }

    public String generateCSV(List<Expense> expenses) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Descrição,Valor,Categoria,Método de Pagamento,Data,Notas\n");
        for (Expense e : expenses) {
            sb.append(String.format("%s,\"%s\",%.2f,%s,%s,%s,\"%s\"\n",
                    e.getId(),
                    escape(e.getDescription()),
                    e.getAmount(),
                    e.getCategory() != null ? e.getCategory().name() : "",
                    e.getPaymentMethod() != null ? e.getPaymentMethod().name() : "",
                    e.getDate(),
                    escape(e.getNotes())));
        }
        return sb.toString();
    }

    public String saveCSV(List<Expense> expenses, YearMonth yearMonth) throws IOException {
        String content = generateCSV(expenses);
        String fileName = String.format("despesas_%d_%02d.csv",
                yearMonth.getYear(), yearMonth.getMonthValue());
        Path filePath = Paths.get(REPORTS_DIR, fileName);
        Files.write(filePath, content.getBytes(StandardCharsets.UTF_8));
        return filePath.toString();
    }

    private String center(String text, int width) {
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        return repeat(" ", padding) + text;
    }

    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private String escape(String text) {
        if (text == null) return "";
        return text.replace("\"", "\"\"");
    }

    private String formatYearMonth(YearMonth ym) {
        String[] months = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        return months[ym.getMonthValue() - 1] + " de " + ym.getYear();
    }
}
