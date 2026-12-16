package com.expensetracker.model;

import java.time.LocalDate;

public class Income extends Transaction {

    public Income(int id, double amount, String description,
                  LocalDate date, Category category) {

        super(id, amount, description, date, category);
    }

    @Override
    public TransactionType getType() {
        return TransactionType.INCOME;
    }
}