
package com.expensetracker.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;


public abstract class Transaction {

    private int id;
    private BigDecimal amount;
    private String description;
    private LocalDate date;
    private Category category;
    private TransactionStatus status;

    // Constructor
    public Transaction(int id, BigDecimal amount, String description,
                       LocalDate date, Category category) {
        this.id = id;
        validateAmount(amount);
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.category = category;
        this.status = TransactionStatus.COMPLETED;
    }
    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero."
            );
        }
    }
    // Getters
    public int getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public Category getCategory() {
        return category;
    }

    public TransactionStatus getStatus() {
        return status;
    }


    // Setters
    public void setAmount(BigDecimal amount) {
        validateAmount(amount);
        this.amount = amount;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    // Abstract method ដែល Child Classes ត្រូវ Override
    public abstract TransactionType getType();

    // បង្ហាញព័ត៌មាន Transaction
    @Override
    public String toString() {
        return String.format(
                "ID: %d | Amount: $%s | Description: %s | Date: %s | Category: %s",
                id,
                amount.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                description,
                date,
                category.getName()
        );
    }
}
