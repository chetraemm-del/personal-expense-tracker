package com.expensetracker.model;

import java.time.LocalDate;

public class Expense extends Transaction {

    public Expense(int id, double amount, String description,
                   LocalDate date, Category category) {

        super(id, amount, description, date, category);
    }

    @Override
    public TransactionType getType() {
        return TransactionType.EXPENSE;
    }
}