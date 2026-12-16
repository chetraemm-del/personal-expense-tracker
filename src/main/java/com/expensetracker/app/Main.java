package com.expensetracker.app;

import com.expensetracker.model.*;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        Category salary = new Category(
                1, "Salary", TransactionType.INCOME
        );

        Category food = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        // Parent reference កំពុងសំដៅទៅ Child Objects
        Transaction income = new Income(
                1, 500, "Monthly Salary",
                LocalDate.now(), salary
        );

        Transaction expense = new Expense(
                2, 20, "Lunch",
                LocalDate.now(), food
        );

        System.out.println(income.getType());
        System.out.println(expense.getType());
    }
}