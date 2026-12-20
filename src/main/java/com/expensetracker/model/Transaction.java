
package com.expensetracker.model;

import java.time.LocalDate;


public abstract class Transaction {

    private int id;
    private double amount;
    private String description;
    private LocalDate date;
    private Category category;
    private TransactionStatus status;

    // Constructor
    public Transaction(int id, double amount, String description,
                       LocalDate date, Category category) {
        this.id = id;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.category = category;
        this.status = TransactionStatus.COMPLETED;
    }

    // Getters
    public int getId() {
        return id;
    }

    public double getAmount() {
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
    public void setAmount(double amount) {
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
                "ID: %d | Amount: $%.2f | Description: %s | Date: %s | Category: %s",
                id,
                amount,
                description,
                date,
                category.getName()
        );
    }
}
