package com.expensetracker.storage;

import com.expensetracker.model.TransactionType;

public class CsvParsingDemo {
    public static void main(String[] args) {
        String line = "1,INCOME,600,Monthly Salary";
        String [] data = line.split(",");
        int id = Integer.parseInt(data[0]);
        TransactionType type = TransactionType.valueOf(data[1]);
        double amount = Double.parseDouble(data[2]);
        String description = data[3];

        System.out.printf("id=%d, type=%s, amount=%.2f, description=%s%n", id, type, amount, description);



    }
}
