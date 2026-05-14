package com.expensemanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import java.io.Serializable;

public class Expense implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String description;
    private double amount;
    private Category category;
    private LocalDate date;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private PaymentMethod paymentMethod;
    private String notes;
    private boolean recurring;
    private RecurrenceType recurrenceType;
    private String attachmentPath;
    private String tags;

    public enum Category {
        ALIMENTACAO("🍔 Alimentação"),
        TRANSPORTE("🚗 Transporte"),
        SAUDE("🏥 Saúde"),
        EDUCACAO("📚 Educação"),
        LAZER("🎮 Lazer"),
        MORADIA("🏠 Moradia"),
        VESTUARIO("👕 Vestuário"),
        TECNOLOGIA("💻 Tecnologia"),
        VIAGEM("✈️ Viagem"),
        OUTROS("📦 Outros");

        private final String displayName;

        Category(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }

        @Override
        public String toString() { return displayName; }
    }

    public enum PaymentMethod {
        DINHEIRO("💵 Dinheiro"),
        CARTAO_CREDITO("💳 Cartão de Crédito"),
        CARTAO_DEBITO("💳 Cartão de Débito"),
        PIX("📱 Pix"),
        TRANSFERENCIA("🏦 Transferência"),
        BOLETO("📄 Boleto");

        private final String displayName;

        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() { return displayName; }

        @Override
        public String toString() { return displayName; }
    }

    public enum RecurrenceType {
        DIARIA, SEMANAL, MENSAL, ANUAL
    }

    public Expense() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.date = LocalDate.now();
        this.recurring = false;
    }

    public Expense(String description, double amount, Category category, PaymentMethod paymentMethod) {
        this();
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.paymentMethod = paymentMethod;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public double getAmount() { return amount; }
    public void setAmount(double amount) {
        this.amount = amount;
        this.updatedAt = LocalDateTime.now();
    }

    public Category getCategory() { return category; }
    public void setCategory(Category category) {
        this.category = category;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) {
        this.date = date;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
        this.updatedAt = LocalDateTime.now();
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isRecurring() { return recurring; }
    public void setRecurring(boolean recurring) { this.recurring = recurring; }

    public RecurrenceType getRecurrenceType() { return recurrenceType; }
    public void setRecurrenceType(RecurrenceType recurrenceType) { this.recurrenceType = recurrenceType; }

    public String getAttachmentPath() { return attachmentPath; }
    public void setAttachmentPath(String attachmentPath) { this.attachmentPath = attachmentPath; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    @Override
    public String toString() {
        return String.format("Expense{id='%s', description='%s', amount=%.2f, category=%s, date=%s}",
                id, description, amount, category, date);
    }
}
