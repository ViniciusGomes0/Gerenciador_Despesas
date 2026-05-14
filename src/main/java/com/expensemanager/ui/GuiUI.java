package com.expensemanager.ui;

import com.expensemanager.model.Expense;
import com.expensemanager.model.Income;
import com.expensemanager.service.ExpenseService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class GuiUI {
    private final ExpenseService service;
    private final YearMonth currentMonth;
    private JFrame frame;
    private JTable expenseTable;
    private DefaultTableModel expenseTableModel;
    private JTable incomeTable;
    private DefaultTableModel incomeTableModel;
    private JLabel totalIncomeLabel;
    private JLabel totalExpensesLabel;
    private JLabel balanceLabel;
    private JComboBox<Expense.Category> categoryCombo;
    private JComboBox<Expense.PaymentMethod> paymentMethodCombo;
    private JComboBox<Income.IncomeCategory> incomeCategoryCombo;
    private JTextField descriptionField;
    private JTextField amountField;
    private JTextField dateField;
    private JTextField incomeDescriptionField;
    private JTextField incomeAmountField;
    private JTextField incomeDateField;
    private JTextArea notesArea;
    private JTextArea incomeNotesArea;

    public GuiUI() {
        this.service = new ExpenseService();
        this.currentMonth = YearMonth.now();
    }

    public void start() {
        SwingUtilities.invokeLater(this::createAndShowGui);
    }

    private void createAndShowGui() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // fallback to default look and feel
        }

        frame = new JFrame("Gerenciador de Despesas");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(980, 680));
        frame.setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Painel", createDashboardPanel());
        tabbedPane.addTab("Despesas", createExpensePanel());
        tabbedPane.addTab("Receitas", createIncomePanel());

        frame.add(tabbedPane, BorderLayout.CENTER);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        refreshDashboard();
        refreshExpenses();
        refreshIncomes();
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setBackground(new Color(245, 247, 250));

        JPanel header = new JPanel(new BorderLayout(12, 12));
        header.setOpaque(false);
        JLabel title = new JLabel("Painel Financeiro");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel subtitle = new JLabel("Resumo rápido das suas receitas e despesas do mês.");
        subtitle.setForeground(new Color(90, 90, 90));
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 14, 14));
        cardsPanel.setOpaque(false);
        cardsPanel.add(createStatCard("Receitas", totalIncomeLabel = new JLabel("R$ 0,00", SwingConstants.CENTER), new Color(220, 245, 230), new Color(0, 120, 0)));
        cardsPanel.add(createStatCard("Despesas", totalExpensesLabel = new JLabel("R$ 0,00", SwingConstants.CENTER), new Color(255, 235, 235), new Color(165, 0, 0)));
        cardsPanel.add(createStatCard("Saldo", balanceLabel = new JLabel("R$ 0,00", SwingConstants.CENTER), new Color(232, 240, 255), new Color(20, 70, 160)));

        JPanel infoPanel = new JPanel(new BorderLayout(12, 12));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(new LineBorder(new Color(205, 210, 215), 1, true));
        infoPanel.setPreferredSize(new Dimension(0, 180));

        JLabel infoTitle = new JLabel("Dicas de controle");
        infoTitle.setFont(infoTitle.getFont().deriveFont(Font.BOLD, 16f));
        JTextArea infoText = new JTextArea("Adicione sua receita logo na aba Receitas para acompanhar seu salário, freelance e outras entradas.\n" +
                "Use o painel de despesas para categorizar e comparar seu saldo mensal.\n" +
                "O dashboard se atualiza automaticamente quando você adiciona uma entrada ou despesa.");
        infoText.setEditable(false);
        infoText.setOpaque(false);
        infoText.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        infoText.setLineWrap(true);
        infoText.setWrapStyleWord(true);
        infoText.setFont(infoText.getFont().deriveFont(14f));

        infoPanel.add(infoTitle, BorderLayout.NORTH);
        infoPanel.add(infoText, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(cardsPanel, BorderLayout.CENTER);
        panel.add(infoPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color background, Color textColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(background);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.setOpaque(true);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        titleLabel.setForeground(new Color(70, 70, 70));

        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 22f));
        valueLabel.setForeground(textColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createExpensePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        expenseTableModel = new DefaultTableModel(new Object[]{"ID", "Descrição", "Valor", "Categoria", "Pagamento", "Data", "Observações"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        expenseTable = new JTable(expenseTableModel);
        expenseTable.removeColumn(expenseTable.getColumnModel().getColumn(0));
        expenseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        expenseTable.setAutoCreateRowSorter(true);

        JScrollPane tableScroll = new JScrollPane(expenseTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Despesas do mês"));

        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(createExpenseForm(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createExpenseForm() {
        JPanel formPanel = new JPanel(new BorderLayout(12, 12));
        formPanel.setBorder(BorderFactory.createTitledBorder("Nova Despesa"));

        JPanel inputGrid = new JPanel(new GridLayout(2, 4, 12, 12));

        descriptionField = new JTextField();
        amountField = new JTextField();
        dateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ISO_DATE));
        notesArea = new JTextArea(3, 20);

        categoryCombo = new JComboBox<>(Expense.Category.values());
        paymentMethodCombo = new JComboBox<>(Expense.PaymentMethod.values());

        inputGrid.add(new JLabel("Descrição:"));
        inputGrid.add(descriptionField);
        inputGrid.add(new JLabel("Valor (R$):"));
        inputGrid.add(amountField);
        inputGrid.add(new JLabel("Categoria:"));
        inputGrid.add(categoryCombo);
        inputGrid.add(new JLabel("Pagamento:"));
        inputGrid.add(paymentMethodCombo);

        JPanel lowerGrid = new JPanel(new BorderLayout(12, 12));
        JPanel datePanel = new JPanel(new BorderLayout(4, 4));
        datePanel.add(new JLabel("Data (YYYY-MM-DD):"), BorderLayout.NORTH);
        datePanel.add(dateField, BorderLayout.CENTER);

        JPanel notesPanel = new JPanel(new BorderLayout(4, 4));
        notesPanel.add(new JLabel("Observações:"), BorderLayout.NORTH);
        notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);

        lowerGrid.add(datePanel, BorderLayout.WEST);
        lowerGrid.add(notesPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        JButton addButton = new JButton("Adicionar");
        addButton.addActionListener(this::handleAddExpense);

        JButton removeButton = new JButton("Remover Selecionada");
        removeButton.addActionListener(this::handleRemoveExpense);

        buttonsPanel.add(removeButton);
        buttonsPanel.add(addButton);

        formPanel.add(inputGrid, BorderLayout.NORTH);
        formPanel.add(lowerGrid, BorderLayout.CENTER);
        formPanel.add(buttonsPanel, BorderLayout.SOUTH);

        return formPanel;
    }

    private JPanel createIncomePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        incomeTableModel = new DefaultTableModel(new Object[]{"ID", "Descrição", "Valor", "Categoria", "Data", "Observações"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        incomeTable = new JTable(incomeTableModel);
        incomeTable.removeColumn(incomeTable.getColumnModel().getColumn(0));
        incomeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        incomeTable.setAutoCreateRowSorter(true);
        incomeTable.setFillsViewportHeight(true);

        JScrollPane tableScroll = new JScrollPane(incomeTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Receitas do mês"));

        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(createIncomeForm(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createIncomeForm() {
        JPanel formPanel = new JPanel(new BorderLayout(12, 12));
        formPanel.setBorder(BorderFactory.createTitledBorder("Adicionar Receita"));

        JPanel inputGrid = new JPanel(new GridLayout(2, 4, 12, 12));

        incomeDescriptionField = new JTextField();
        incomeAmountField = new JTextField();
        incomeDateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ISO_DATE));
        incomeNotesArea = new JTextArea(3, 20);

        incomeCategoryCombo = new JComboBox<>(Income.IncomeCategory.values());

        inputGrid.add(new JLabel("Descrição:"));
        inputGrid.add(incomeDescriptionField);
        inputGrid.add(new JLabel("Valor (R$):"));
        inputGrid.add(incomeAmountField);
        inputGrid.add(new JLabel("Categoria:"));
        inputGrid.add(incomeCategoryCombo);
        inputGrid.add(new JLabel("Data (YYYY-MM-DD):"));
        inputGrid.add(incomeDateField);

        JPanel notesPanel = new JPanel(new BorderLayout(4, 4));
        notesPanel.add(new JLabel("Observações:"), BorderLayout.NORTH);
        notesPanel.add(new JScrollPane(incomeNotesArea), BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        JButton addButton = new JButton("Adicionar Receita");
        addButton.addActionListener(this::handleAddIncome);

        JButton removeButton = new JButton("Remover Selecionada");
        removeButton.addActionListener(this::handleRemoveIncome);

        buttonsPanel.add(removeButton);
        buttonsPanel.add(addButton);

        formPanel.add(inputGrid, BorderLayout.NORTH);
        formPanel.add(notesPanel, BorderLayout.CENTER);
        formPanel.add(buttonsPanel, BorderLayout.SOUTH);
        return formPanel;
    }

    private void handleAddExpense(ActionEvent event) {
        try {
            String description = descriptionField.getText().trim();
            if (description.isEmpty()) {
                showError("Descrição não pode ficar vazia.");
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                showError("Valor inválido. Use apenas números.");
                return;
            }

            Expense.Category category = (Expense.Category) categoryCombo.getSelectedItem();
            Expense.PaymentMethod paymentMethod = (Expense.PaymentMethod) paymentMethodCombo.getSelectedItem();
            LocalDate date;
            try {
                date = LocalDate.parse(dateField.getText().trim(), DateTimeFormatter.ISO_DATE);
            } catch (DateTimeParseException e) {
                showError("Data inválida. Use o formato YYYY-MM-DD.");
                return;
            }

            String notes = notesArea.getText().trim();
            service.addExpense(description, amount, category, paymentMethod, date, notes);
            clearForm();
            refreshExpenses();
            refreshDashboard();
            showInfo("Despesa adicionada com sucesso.");
        } catch (Exception ex) {
            showError("Erro ao adicionar despesa: " + ex.getMessage());
        }
    }

    private void handleAddIncome(ActionEvent event) {
        try {
            String description = incomeDescriptionField.getText().trim();
            if (description.isEmpty()) {
                showError("Descrição não pode ficar vazia.");
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(incomeAmountField.getText().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                showError("Valor inválido. Use apenas números.");
                return;
            }

            Income.IncomeCategory category = (Income.IncomeCategory) incomeCategoryCombo.getSelectedItem();
            LocalDate date;
            try {
                date = LocalDate.parse(incomeDateField.getText().trim(), DateTimeFormatter.ISO_DATE);
            } catch (DateTimeParseException e) {
                showError("Data inválida. Use o formato YYYY-MM-DD.");
                return;
            }

            String notes = incomeNotesArea.getText().trim();
            service.addIncome(description, amount, category, date, notes);
            clearIncomeForm();
            refreshIncomes();
            refreshDashboard();
            showInfo("Receita adicionada com sucesso.");
        } catch (Exception ex) {
            showError("Erro ao adicionar receita: " + ex.getMessage());
        }
    }

    private void handleRemoveIncome(ActionEvent event) {
        int selectedRow = incomeTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Selecione uma receita para remover.");
            return;
        }

        int modelRow = incomeTable.convertRowIndexToModel(selectedRow);
        String id = incomeTableModel.getValueAt(modelRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Deseja remover esta receita?",
                "Confirmar remoção",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.deleteIncome(id);
            refreshIncomes();
            refreshDashboard();
            showInfo("Receita removida.");
        } catch (Exception ex) {
            showError("Erro ao remover receita: " + ex.getMessage());
        }
    }

    private void handleRemoveExpense(ActionEvent event) {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Selecione uma despesa para remover.");
            return;
        }

        int modelRow = expenseTable.convertRowIndexToModel(selectedRow);
        String id = expenseTableModel.getValueAt(modelRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Deseja remover esta despesa?",
                "Confirmar remoção",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.deleteExpense(id);
            refreshExpenses();
            refreshDashboard();
            showInfo("Despesa removida.");
        } catch (Exception ex) {
            showError("Erro ao remover despesa: " + ex.getMessage());
        }
    }

    private void refreshExpenses() {
        expenseTableModel.setRowCount(0);
        List<Expense> expenses = service.getExpensesByMonth(currentMonth);
        for (Expense expense : expenses) {
            expenseTableModel.addRow(new Object[]{
                    expense.getId(),
                    expense.getDescription(),
                    String.format("R$ %.2f", expense.getAmount()),
                    expense.getCategory().getDisplayName(),
                    expense.getPaymentMethod().getDisplayName(),
                    expense.getDate(),
                    expense.getNotes() == null ? "" : expense.getNotes()
            });
        }
    }

    private void refreshIncomes() {
        incomeTableModel.setRowCount(0);
        List<Income> incomes = service.getIncomesByMonth(currentMonth);
        for (Income income : incomes) {
            incomeTableModel.addRow(new Object[]{
                    income.getId(),
                    income.getDescription(),
                    String.format("R$ %.2f", income.getAmount()),
                    income.getCategory().getDisplayName(),
                    income.getDate(),
                    income.getNotes() == null ? "" : income.getNotes()
            });
        }
    }

    private void clearIncomeForm() {
        incomeDescriptionField.setText("");
        incomeAmountField.setText("");
        incomeDateField.setText(LocalDate.now().format(DateTimeFormatter.ISO_DATE));
        incomeNotesArea.setText("");
        incomeCategoryCombo.setSelectedIndex(0);
    }

    private void refreshDashboard() {
        ExpenseService.MonthlySummary summary = service.getMonthlySummary(currentMonth);
        totalIncomeLabel.setText(String.format("Receitas: R$ %.2f", summary.getTotalIncome()));
        totalExpensesLabel.setText(String.format("Despesas: R$ %.2f", summary.getTotalExpenses()));
        balanceLabel.setText(String.format("Saldo: R$ %.2f", summary.getBalance()));
        if (summary.getBalance() < 0) {
            balanceLabel.setForeground(new Color(192, 0, 0));
        } else {
            balanceLabel.setForeground(new Color(0, 128, 0));
        }
    }

    private void clearForm() {
        descriptionField.setText("");
        amountField.setText("");
        dateField.setText(LocalDate.now().format(DateTimeFormatter.ISO_DATE));
        notesArea.setText("");
        categoryCombo.setSelectedIndex(0);
        paymentMethodCombo.setSelectedIndex(0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(frame, message, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }
}
