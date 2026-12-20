package com.expensetracker.storage;

import com.expensetracker.model.*;

import java.time.LocalDate;

public class CsvParsingDemo {
    public static void main(String[] args) {
        String line = "1,INCOME,600,Monthly Salary,2026-12-18,1,COMPLETED";
        String [] data = line.split(",");
        int id = Integer.parseInt(data[0]);

        TransactionType type = TransactionType.valueOf(data[1]);

        double amount = Double.parseDouble(data[2]);

        String description = data[3];

        LocalDate date = LocalDate.parse(data[4]);

        int categoryId = Integer.parseInt(data[5]);

        TransactionStatus status = TransactionStatus.valueOf(data[6]);

        System.out.printf("""
        ID: %d
        Type: %s
        Amount: %.2f
        Description: %s
        Date: %s
        Category ID: %d
        Status: %s
        """,
                id, type, amount, description, date, categoryId, status
        );

        Category category1 = new Category(
                1, "Salary", TransactionType.INCOME
        );
        Category category2 = new Category(
                2, "Food", TransactionType.EXPENSE
        );
        Category category = categoryId == 1 ? category1 : category2;
        Transaction transaction;

        if (type == TransactionType.INCOME) {
            transaction = new Income(
                    id, amount, description, date, category
            );
        } else {
            transaction = new Expense(
                    id, amount, description, date, category
            );
        }
        transaction.setStatus(status);
        System.out.println(transaction);


    }
}
