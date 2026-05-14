package com.expensemanager.ui;

import com.expensemanager.model.Budget;
import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.report.ReportGenerator;
import com.expensemanager.service.ExpenseService;
import com.expensemanager.util.CurrencyFormatter;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

public class ConsoleUI {
    private static final String RESET   = "\u001B[0m";
    private static final String BOLD    = "\u001B[1m";
    private static final String RED     = "\u001B[31m";
    private static final String GREEN   = "\u001B[32m";
    private static final String YELLOW  = "\u001B[33m";
    private static final String BLUE    = "\u001B[34m";
    private static final String MAGENTA = "\u001B[35m";
    private static final String CYAN    = "\u001B[36m";
    private static final String WHITE   = "\u001B[97m";
    private static final String BG_DARK = "\u001B[48;5;235m";

    private final Scanner scanner;
    private final ExpenseService service;
    private final ReportGenerator reportGenerator;
    private YearMonth currentMonth;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.service = new ExpenseService();
        this.reportGenerator = new ReportGenerator();
        this.currentMonth = YearMonth.now();
    }

    private static String repeat(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = readLine("Escolha uma opção");
            switch (choice) {
                case "1":
                    showDashboard();
                    break;
                case "2":
                    manageExpenses();
                    break;
                case "3":
                    manageIncomes();
                    break;
                case "4":
                    manageBudgets();
                    break;
                case "5":
                    showReports();
                    break;
                case "6":
                    changeMonth();
                    break;
                case "7":
                    showSettings();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    printError("Opção inválida. Tente novamente.");
                    break;
            }
        }
        printSuccess("\n👋 Até logo! Boas finanças!\n");
    }

    // ==================== BANNER ====================

    private void printBanner() {
        clearScreen();
        System.out.println(CYAN + BOLD);
        System.out.println("  ╔══════════════════════════════════════════════════════════╗");
        System.out.println("  ║        💰 GERENCIADOR DE DESPESAS AVANÇADO 💰           ║");
        System.out.println("  ║                   Versão 2.0 Pro                        ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    // ==================== MAIN MENU ====================

    private void printMainMenu() {
        System.out.println("\n" + BOLD + BLUE + "  ┌─────────────── MENU PRINCIPAL ───────────────┐" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  " + CYAN + currentMonthLabel() + RESET);
        System.out.println(BLUE + "  ├───────────────────────────────────────────────┤" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  [1] 📊 Dashboard                              " + BLUE + "│" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  [2] 💸 Gerenciar Despesas                     " + BLUE + "│" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  [3] 💵 Gerenciar Receitas                     " + BLUE + "│" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  [4] 🎯 Gerenciar Orçamentos                   " + BLUE + "│" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  [5] 📈 Relatórios e Exportação                " + BLUE + "│" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  [6] 📅 Trocar Mês/Ano                         " + BLUE + "│" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  [7] ⚙️  Configurações                          " + BLUE + "│" + RESET);
        System.out.println(BLUE + "  │" + RESET + "  [0] ❌ Sair                                   " + BLUE + "│" + RESET);
        System.out.println(BLUE + "  └───────────────────────────────────────────────┘" + RESET);
    }

    // ==================== DASHBOARD ====================

    private void showDashboard() {
        clearScreen();
        printBanner();
        ExpenseService.MonthlySummary summary = service.getMonthlySummary(currentMonth);
        String sep = repeat("─", 58);

        System.out.println(BOLD + CYAN + "  📊 DASHBOARD — " + monthName(currentMonth) + RESET);
        System.out.println("  " + sep);

        // Financial cards
        double balance = summary.getBalance();
        String balanceColor = balance >= 0 ? GREEN : RED;
        System.out.printf("  %s%-18s%s  %s%-18s%s  %s%-18s%s%n",
                GREEN + BOLD, "💚 RECEITAS", RESET,
                RED + BOLD, "❤️  DESPESAS", RESET,
                balanceColor + BOLD, "💡 SALDO", RESET);
        System.out.printf("  %s%-18s%s  %s%-18s%s  %s%-18s%s%n",
                GREEN, CurrencyFormatter.format(summary.getTotalIncome()), RESET,
                RED, CurrencyFormatter.format(summary.getTotalExpenses()), RESET,
                balanceColor, CurrencyFormatter.format(Math.abs(balance)) + (balance < 0 ? " ⬇" : " ⬆"), RESET);

        System.out.println("\n  " + sep);

        // Category chart
        if (!summary.getByCategory().isEmpty()) {
            System.out.println(BOLD + "  📂 DESPESAS POR CATEGORIA" + RESET);
            List<Map.Entry<Expense.Category, Double>> sorted = new ArrayList<>(summary.getByCategory().entrySet());
            sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
            for (Map.Entry<Expense.Category, Double> e : sorted) {
                double pct = summary.getTotalExpenses() > 0
                        ? (e.getValue() / summary.getTotalExpenses()) * 100 : 0;
                String bar = CYAN + CurrencyFormatter.formatBar(e.getValue(), summary.getTotalExpenses(), 24) + RESET;
                System.out.printf("  %-22s %s %5.1f%% %s%n",
                        e.getKey().getDisplayName(), bar, pct,
                        YELLOW + CurrencyFormatter.format(e.getValue()) + RESET);
            }
        } else {
            System.out.println("  " + YELLOW + "Nenhuma despesa registrada neste mês." + RESET);
        }

        // Budget alerts
        Map<Expense.Category, ExpenseService.BudgetStatus> budgets = summary.getBudgetStatus();
        if (!budgets.isEmpty()) {
            System.out.println("\n  " + sep);
            System.out.println(BOLD + "  🎯 ALERTAS DE ORÇAMENTO" + RESET);
            for (ExpenseService.BudgetStatus bs : budgets.values()) {
                String pctBar = CurrencyFormatter.formatBar(bs.getSpent(), bs.getBudget().getLimitAmount(), 20);
                String color = bs.isOverBudget() ? RED : (bs.getPercentage() >= 80 ? YELLOW : GREEN);
                System.out.printf("  %s %-18s %s%s%s %.0f%%  %s / %s%n",
                        bs.getStatusIcon(),
                        bs.getBudget().getCategory().getDisplayName(),
                        color, pctBar, RESET,
                        bs.getPercentage(),
                        CurrencyFormatter.format(bs.getSpent()),
                        CurrencyFormatter.format(bs.getBudget().getLimitAmount()));
            }
        }

        // Top expenses
        if (!summary.getTopExpenses().isEmpty()) {
            System.out.println("\n  " + sep);
            System.out.println(BOLD + "  🏆 TOP DESPESAS DO MÊS" + RESET);
            int i = 1;
            for (Expense e : summary.getTopExpenses()) {
                System.out.printf("  %d. %-30s %s%s%s  %s%n",
                        i++,
                        truncate(e.getDescription(), 30),
                        RED, CurrencyFormatter.format(e.getAmount()), RESET,
                        e.getCategory().getDisplayName());
            }
        }

        System.out.println("\n  " + sep);
        pause();
    }

    // ==================== EXPENSES ====================

    private void manageExpenses() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + BOLD + MAGENTA + "  ══ GERENCIAR DESPESAS ══" + RESET);
            System.out.println("  [1] ➕ Adicionar Despesa");
            System.out.println("  [2] 📋 Listar Despesas do Mês");
            System.out.println("  [3] 🔍 Buscar Despesas");
            System.out.println("  [4] ✏️  Editar Despesa");
            System.out.println("  [5] 🗑️  Excluir Despesa");
            System.out.println("  [6] 📊 Por Categoria");
            System.out.println("  [0] ← Voltar");
            String choice = readLine("Opção");
            switch (choice) {
                case "1":
                    addExpense();
                    break;
                case "2":
                    listExpenses();
                    break;
                case "3":
                    searchExpenses();
                    break;
                case "4":
                    editExpense();
                    break;
                case "5":
                    deleteExpense();
                    break;
                case "6":
                    expensesByCategory();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    printError("Opção inválida.");
                    break;
            }
        }
    }

    private void addExpense() {
        System.out.println("\n" + BOLD + "  ➕ NOVA DESPESA" + RESET);
        String description = readLine("  Descrição");
        if (description.trim().isEmpty()) { printError("Descrição não pode ser vazia."); return; }

        double amount = readDouble("  Valor (R$)");
        if (amount <= 0) { printError("Valor inválido."); return; }

        Expense.Category category = selectCategory();
        if (category == null) return;

        Expense.PaymentMethod method = selectPaymentMethod();
        if (method == null) return;

        LocalDate date = readDate("  Data (dd/MM/yyyy) [Enter = hoje]");
        String notes = readLine("  Notas (opcional)");

        try {
            Expense expense = service.addExpense(description, amount, category, method, date, notes);
            printSuccess("✅ Despesa adicionada com sucesso! ID: " + expense.getId().substring(0, 8) + "...");
        } catch (Exception e) {
            printError("Erro: " + e.getMessage());
        }
    }

    private void listExpenses() {
        List<Expense> expenses = service.getExpensesByMonth(currentMonth);
        System.out.println("\n" + BOLD + "  📋 DESPESAS DE " + monthName(currentMonth).toUpperCase() + RESET);
        if (expenses.isEmpty()) {
            System.out.println("  " + YELLOW + "Nenhuma despesa neste mês." + RESET);
        } else {
            printExpenseTable(expenses);
        }
        pause();
    }

    private void searchExpenses() {
        String query = readLine("  🔍 Buscar por descrição");
        List<Expense> results = service.searchExpenses(query);
        System.out.println("\n  " + results.size() + " resultado(s) para: \"" + query + "\"");
        if (!results.isEmpty()) printExpenseTable(results);
        pause();
    }

    private void editExpense() {
        listExpenses();
        String id = readLine("  ID da despesa (primeiros 8 chars)");
        List<Expense> all = service.getAllExpenses();
        Optional<Expense> found = all.stream()
                .filter(e -> e.getId().startsWith(id))
                .findFirst();
        if (!found.isPresent()) { printError("Despesa não encontrada."); return; }

        Expense expense = found.get();
        System.out.println("  Editando: " + expense.getDescription() + " — " + CurrencyFormatter.format(expense.getAmount()));
        System.out.println("  (Pressione Enter para manter o valor atual)");

        String desc = readLine("  Nova descrição [" + expense.getDescription() + "]");
        String amtStr = readLine("  Novo valor [" + expense.getAmount() + "]");
        double amt = amtStr.trim().isEmpty() ? expense.getAmount() : parseDouble(amtStr);
        Expense.Category cat = selectCategoryOptional(expense.getCategory());
        Expense.PaymentMethod method = selectPaymentMethodOptional(expense.getPaymentMethod());
        String notes = readLine("  Notas [" + (expense.getNotes() != null ? expense.getNotes() : "") + "]");

        try {
            service.updateExpense(expense.getId(),
                    desc.trim().isEmpty() ? expense.getDescription() : desc,
                    amt,
                    cat,
                    method,
                    null,
                    notes.trim().isEmpty() ? expense.getNotes() : notes);
            printSuccess("✅ Despesa atualizada com sucesso!");
        } catch (Exception e) {
            printError("Erro: " + e.getMessage());
        }
    }

    private void deleteExpense() {
        listExpenses();
        String id = readLine("  ID da despesa para excluir");
        List<Expense> all = service.getAllExpenses();
        Optional<Expense> found = all.stream().filter(e -> e.getId().startsWith(id)).findFirst();
        if (!found.isPresent()) { printError("Despesa não encontrada."); return; }

        Expense e = found.get();
        System.out.printf("  Confirma exclusão de \"%s\" (%s)? [s/N] ",
                e.getDescription(), CurrencyFormatter.format(e.getAmount()));
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("s")) {
            service.deleteExpense(e.getId());
            printSuccess("✅ Despesa excluída.");
        } else {
            System.out.println("  Operação cancelada.");
        }
    }

    private void expensesByCategory() {
        System.out.println("\n  Selecione a categoria:");
        Expense.Category[] cats = Expense.Category.values();
        for (int i = 0; i < cats.length; i++) {
            System.out.println("  [" + (i + 1) + "] " + cats[i].getDisplayName());
        }
        int idx = (int) readDouble("  Opção") - 1;
        if (idx < 0 || idx >= cats.length) { printError("Inválido."); return; }
        List<Expense> expenses = service.getAllExpenses().stream()
                .filter(e -> e.getCategory() == cats[idx])
                .collect(Collectors.toList());
        System.out.println("\n  Despesas em " + cats[idx].getDisplayName() + ": " + expenses.size());
        if (!expenses.isEmpty()) printExpenseTable(expenses);
        pause();
    }

    private void printExpenseTable(List<Expense> expenses) {
        System.out.println("\n  " + BOLD + String.format("%-8s %-28s %-12s %-20s %-12s", "ID", "DESCRIÇÃO", "VALOR", "CATEGORIA", "DATA") + RESET);
        System.out.println("  " + repeat("─", 82));
        for (Expense e : expenses) {
            System.out.printf("  %s%-8s%s %-28s %s%-12s%s %-20s %-12s%n",
                    CYAN, e.getId().substring(0, 8), RESET,
                    truncate(e.getDescription(), 28),
                    RED, CurrencyFormatter.format(e.getAmount()), RESET,
                    e.getCategory() != null ? e.getCategory().getDisplayName() : "-",
                    CurrencyFormatter.formatDate(e.getDate()));
        }
        double total = expenses.stream().mapToDouble(Expense::getAmount).sum();
        System.out.println("  " + repeat("─", 82));
        System.out.printf("  %s%-8s %-28s %-12s%s%n", BOLD, "", "TOTAL:", CurrencyFormatter.format(total), RESET);
    }

    // ==================== INCOMES ====================

    private void manageIncomes() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + BOLD + GREEN + "  ══ GERENCIAR RECEITAS ══" + RESET);
            System.out.println("  [1] ➕ Adicionar Receita");
            System.out.println("  [2] 📋 Listar Receitas do Mês");
            System.out.println("  [3] 🗑️  Excluir Receita");
            System.out.println("  [0] ← Voltar");
            String choice = readLine("Opção");
            switch (choice) {
                case "1":
                    addIncome();
                    break;
                case "2":
                    listIncomes();
                    break;
                case "3":
                    deleteIncome();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    printError("Opção inválida.");
                    break;
            }
        }
    }

    private void addIncome() {
        System.out.println("\n" + BOLD + "  ➕ NOVA RECEITA" + RESET);
        String description = readLine("  Descrição");
        double amount = readDouble("  Valor (R$)");
        if (amount <= 0) { printError("Valor inválido."); return; }

        System.out.println("  Categoria:");
        Income.IncomeCategory[] cats = Income.IncomeCategory.values();
        for (int i = 0; i < cats.length; i++)
            System.out.println("    [" + (i + 1) + "] " + cats[i].getDisplayName());
        int idx = (int) readDouble("  Opção") - 1;
        Income.IncomeCategory category = (idx >= 0 && idx < cats.length) ? cats[idx] : Income.IncomeCategory.OUTROS;

        LocalDate date = readDate("  Data [Enter = hoje]");
        String notes = readLine("  Notas (opcional)");

        service.addIncome(description, amount, category, date, notes);
        printSuccess("✅ Receita adicionada com sucesso!");
    }

    private void listIncomes() {
        List<Income> incomes = service.getIncomesByMonth(currentMonth);
        System.out.println("\n" + BOLD + "  📋 RECEITAS DE " + monthName(currentMonth).toUpperCase() + RESET);
        if (incomes.isEmpty()) {
            System.out.println("  " + YELLOW + "Nenhuma receita neste mês." + RESET);
        } else {
            System.out.println("  " + BOLD + String.format("%-8s %-28s %-12s %-20s %-12s", "ID", "DESCRIÇÃO", "VALOR", "CATEGORIA", "DATA") + RESET);
            System.out.println("  " + repeat("─", 82));
            for (Income i : incomes) {
                System.out.printf("  %s%-8s%s %-28s %s%-12s%s %-20s %-12s%n",
                        CYAN, i.getId().substring(0, 8), RESET,
                        truncate(i.getDescription(), 28),
                        GREEN, CurrencyFormatter.format(i.getAmount()), RESET,
                        i.getCategory() != null ? i.getCategory().getDisplayName() : "-",
                        CurrencyFormatter.formatDate(i.getDate()));
            }
            double total = incomes.stream().mapToDouble(Income::getAmount).sum();
            System.out.println("  " + repeat("─", 82));
            System.out.printf("  %s%-8s %-28s %-12s%s%n", BOLD, "", "TOTAL:", CurrencyFormatter.format(total), RESET);
        }
        pause();
    }

    private void deleteIncome() {
        listIncomes();
        String id = readLine("  ID da receita para excluir");
        List<Income> all = service.getIncomesByMonth(currentMonth);
        Optional<Income> found = all.stream().filter(i -> i.getId().startsWith(id)).findFirst();
        if (!found.isPresent()) { printError("Receita não encontrada."); return; }

        Income income = found.get();
        System.out.printf("  Confirma exclusão de \"%s\"? [s/N] ", income.getDescription());
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("s")) {
            service.deleteIncome(income.getId());
            printSuccess("✅ Receita excluída.");
        }
    }

    // ==================== BUDGETS ====================

    private void manageBudgets() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + BOLD + YELLOW + "  ══ GERENCIAR ORÇAMENTOS ══" + RESET);
            System.out.println("  [1] ➕ Definir Orçamento");
            System.out.println("  [2] 📋 Ver Orçamentos do Mês");
            System.out.println("  [3] 🗑️  Remover Orçamento");
            System.out.println("  [0] ← Voltar");
            String choice = readLine("Opção");
            switch (choice) {
                case "1":
                    setBudget();
                    break;
                case "2":
                    listBudgets();
                    break;
                case "3":
                    deleteBudget();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    printError("Opção inválida.");
                    break;
            }
        }
    }

    private void setBudget() {
        System.out.println("\n  🎯 DEFINIR ORÇAMENTO para " + monthName(currentMonth));
        Expense.Category category = selectCategory();
        if (category == null) return;
        double limit = readDouble("  Limite (R$)");
        if (limit <= 0) { printError("Valor inválido."); return; }
        service.setBudget(category, limit, currentMonth);
        printSuccess("✅ Orçamento definido: " + category.getDisplayName() + " → " + CurrencyFormatter.format(limit));
    }

    private void listBudgets() {
        Map<Expense.Category, ExpenseService.BudgetStatus> statuses = service.getBudgetStatus(currentMonth);
        System.out.println("\n  " + BOLD + "🎯 ORÇAMENTOS DE " + monthName(currentMonth).toUpperCase() + RESET);
        if (statuses.isEmpty()) {
            System.out.println("  " + YELLOW + "Nenhum orçamento definido." + RESET);
        } else {
            System.out.println("  " + BOLD + String.format("%-3s %-20s %-12s %-12s %-12s %-8s", "ST", "CATEGORIA", "LIMITE", "GASTO", "RESTANTE", "%") + RESET);
            System.out.println("  " + repeat("─", 70));
            for (ExpenseService.BudgetStatus bs : statuses.values()) {
                String color = bs.isOverBudget() ? RED : (bs.getPercentage() >= 80 ? YELLOW : GREEN);
                System.out.printf("  %-3s %-20s %s%-12s %-12s %-12s %.0f%%%s%n",
                        bs.getStatusIcon(),
                        bs.getBudget().getCategory().getDisplayName(),
                        color,
                        CurrencyFormatter.format(bs.getBudget().getLimitAmount()),
                        CurrencyFormatter.format(bs.getSpent()),
                        CurrencyFormatter.format(bs.getRemaining()),
                        bs.getPercentage(),
                        RESET);
            }
        }
        pause();
    }

    private void deleteBudget() {
        List<Budget> budgets = service.getBudgetsByMonth(currentMonth);
        if (budgets.isEmpty()) { printError("Nenhum orçamento para remover."); return; }
        for (int i = 0; i < budgets.size(); i++)
            System.out.printf("  [%d] %s — %s%n", i + 1,
                    budgets.get(i).getCategory().getDisplayName(),
                    CurrencyFormatter.format(budgets.get(i).getLimitAmount()));
        int idx = (int) readDouble("  Opção") - 1;
        if (idx < 0 || idx >= budgets.size()) { printError("Inválido."); return; }
        service.deleteBudget(budgets.get(idx).getId());
        printSuccess("✅ Orçamento removido.");
    }

    // ==================== REPORTS ====================

    private void showReports() {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + BOLD + BLUE + "  ══ RELATÓRIOS ══" + RESET);
            System.out.println("  [1] 📊 Relatório Mensal (tela)");
            System.out.println("  [2] 💾 Exportar Relatório TXT");
            System.out.println("  [3] 📄 Exportar Despesas CSV");
            System.out.println("  [4] 📈 Tendência Anual");
            System.out.println("  [0] ← Voltar");
            String choice = readLine("Opção");
            switch (choice) {
                case "1":
                    showMonthlyReport();
                    break;
                case "2":
                    exportTextReport();
                    break;
                case "3":
                    exportCSV();
                    break;
                case "4":
                    showAnnualTrend();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    printError("Opção inválida.");
                    break;
            }
        }
    }

    private void showMonthlyReport() {
        ExpenseService.MonthlySummary summary = service.getMonthlySummary(currentMonth);
        System.out.println(reportGenerator.generateMonthlyTextReport(summary));
        pause();
    }

    private void exportTextReport() {
        try {
            ExpenseService.MonthlySummary summary = service.getMonthlySummary(currentMonth);
            String path = reportGenerator.saveReportToFile(summary);
            printSuccess("✅ Relatório salvo em: " + path);
        } catch (Exception e) {
            printError("Erro ao exportar: " + e.getMessage());
        }
        pause();
    }

    private void exportCSV() {
        try {
            List<Expense> expenses = service.getExpensesByMonth(currentMonth);
            String path = reportGenerator.saveCSV(expenses, currentMonth);
            printSuccess("✅ CSV exportado: " + path);
        } catch (Exception e) {
            printError("Erro ao exportar: " + e.getMessage());
        }
        pause();
    }

    private void showAnnualTrend() {
        int year = currentMonth.getYear();
        Map<String, Double> expenses = service.getMonthlyExpenseTrend(year);
        Map<String, Double> incomes = service.getMonthlyIncomeTrend(year);

        System.out.println("\n" + BOLD + "  📈 TENDÊNCIA ANUAL — " + year + RESET);
        System.out.println("  " + repeat("─", 60));

        double maxVal = 0;
        for (double v : expenses.values()) if (v > maxVal) maxVal = v;
        for (double v : incomes.values()) if (v > maxVal) maxVal = v;

        String[] months = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
        String[] monthNames = {"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};

        for (int m = 0; m < 12; m++) {
            String key = months[m] + "/" + year;
            double expVal = expenses.getOrDefault(key, 0.0);
            double incVal = incomes.getOrDefault(key, 0.0);
            String expBar = RED + CurrencyFormatter.formatBar(expVal, maxVal, 20) + RESET;
            String incBar = GREEN + CurrencyFormatter.formatBar(incVal, maxVal, 20) + RESET;
            System.out.printf("  %s  %s%s  %s%s  %s / %s%n",
                    monthNames[m], expBar,
                    RED + String.format("%-12s", CurrencyFormatter.format(expVal)) + RESET,
                    incBar,
                    GREEN + String.format("%-12s", CurrencyFormatter.format(incVal)) + RESET,
                    "Desp.", "Rec.");
        }
        System.out.println("  " + RED + "█" + RESET + " Despesas   " + GREEN + "█" + RESET + " Receitas");
        pause();
    }

    // ==================== SETTINGS ====================

    private void changeMonth() {
        System.out.println("  Mês atual: " + monthName(currentMonth));
        String input = readLine("  Novo mês (MM/YYYY) ou Enter para hoje");
        if (input.trim().isEmpty()) {
            currentMonth = YearMonth.now();
        } else {
            try {
                currentMonth = YearMonth.parse(input, DateTimeFormatter.ofPattern("MM/yyyy"));
                printSuccess("✅ Mês alterado para: " + monthName(currentMonth));
            } catch (DateTimeParseException e) {
                printError("Formato inválido. Use MM/YYYY");
            }
        }
    }

    private void showSettings() {
        System.out.println("\n" + BOLD + "  ⚙️  CONFIGURAÇÕES" + RESET);
        System.out.println("  Mês atual:    " + monthName(currentMonth));
        System.out.println("  Total despesas registradas: " + service.getAllExpenses().size());
        System.out.println("  Dados salvos em: " + com.expensemanager.util.DataSerializer.getDataDir());
        pause();
    }

    // ==================== HELPERS ====================

    private Expense.Category selectCategory() {
        System.out.println("  Categoria:");
        Expense.Category[] cats = Expense.Category.values();
        for (int i = 0; i < cats.length; i++)
            System.out.println("    [" + (i + 1) + "] " + cats[i].getDisplayName());
        System.out.println("    [0] Cancelar");
        int idx = (int) readDouble("  Opção") - 1;
        if (idx < 0 || idx >= cats.length) return null;
        return cats[idx];
    }

    private Expense.Category selectCategoryOptional(Expense.Category current) {
        System.out.println("  Categoria [" + (current != null ? current.getDisplayName() : "—") + "] (Enter para manter):");
        Expense.Category[] cats = Expense.Category.values();
        for (int i = 0; i < cats.length; i++)
            System.out.println("    [" + (i + 1) + "] " + cats[i].getDisplayName());
        String input = readLine("  Opção");
        if (input.trim().isEmpty()) return current;
        try {
            int idx = Integer.parseInt(input) - 1;
            return (idx >= 0 && idx < cats.length) ? cats[idx] : current;
        } catch (NumberFormatException e) { return current; }
    }

    private Expense.PaymentMethod selectPaymentMethod() {
        System.out.println("  Método de Pagamento:");
        Expense.PaymentMethod[] methods = Expense.PaymentMethod.values();
        for (int i = 0; i < methods.length; i++)
            System.out.println("    [" + (i + 1) + "] " + methods[i].getDisplayName());
        System.out.println("    [0] Cancelar");
        int idx = (int) readDouble("  Opção") - 1;
        if (idx < 0 || idx >= methods.length) return null;
        return methods[idx];
    }

    private Expense.PaymentMethod selectPaymentMethodOptional(Expense.PaymentMethod current) {
        System.out.println("  Método [" + (current != null ? current.getDisplayName() : "—") + "] (Enter para manter):");
        Expense.PaymentMethod[] methods = Expense.PaymentMethod.values();
        for (int i = 0; i < methods.length; i++)
            System.out.println("    [" + (i + 1) + "] " + methods[i].getDisplayName());
        String input = readLine("  Opção");
        if (input.trim().isEmpty()) return current;
        try {
            int idx = Integer.parseInt(input) - 1;
            return (idx >= 0 && idx < methods.length) ? methods[idx] : current;
        } catch (NumberFormatException e) { return current; }
    }

    private String readLine(String prompt) {
        System.out.print("  " + CYAN + prompt + ": " + RESET);
        return scanner.nextLine().trim();
    }

    private double readDouble(String prompt) {
        System.out.print("  " + CYAN + prompt + ": " + RESET);
        try { return Double.parseDouble(scanner.nextLine().trim().replace(",", ".")); }
        catch (NumberFormatException e) { return 0; }
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s.replace(",", ".")); }
        catch (NumberFormatException e) { return 0; }
    }

    private LocalDate readDate(String prompt) {
        System.out.print("  " + CYAN + prompt + ": " + RESET);
        String input = scanner.nextLine().trim();
        if (input.trim().isEmpty()) return LocalDate.now();
        try { return LocalDate.parse(input, DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
        catch (DateTimeParseException e) { return LocalDate.now(); }
    }

    private void pause() {
        System.out.print("\n  " + YELLOW + "Pressione Enter para continuar..." + RESET);
        scanner.nextLine();
    }

    private void printSuccess(String msg) {
        System.out.println("\n  " + GREEN + BOLD + msg + RESET);
    }

    private void printError(String msg) {
        System.out.println("\n  " + RED + "⚠️  " + msg + RESET);
    }

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private String monthName(YearMonth ym) {
        String[] months = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        return months[ym.getMonthValue() - 1] + "/" + ym.getYear();
    }

    private String currentMonthLabel() {
        return "📅 Período: " + monthName(currentMonth);
    }
}
