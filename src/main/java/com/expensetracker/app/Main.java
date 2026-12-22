package com.expensetracker.app;

import com.expensetracker.model.*;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.CsvCategoryRepository;
import com.expensetracker.repository.CsvTransactionRepository;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.service.TransactionService;

import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        CategoryRepository categoryRepository = new CsvCategoryRepository();
        TransactionRepository repository = new CsvTransactionRepository(categoryRepository);
        TransactionService transactionService = new TransactionService(repository, categoryRepository);
        List<Transaction> transactions = transactionService.getAllTransactions();
        for(Transaction transaction : transactions){
            System.out.println(transaction);
        }
    }
}