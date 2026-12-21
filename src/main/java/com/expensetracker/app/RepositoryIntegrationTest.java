
package com.expensetracker.app;

import com.expensetracker.model.Transaction;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.CsvCategoryRepository;
import com.expensetracker.repository.CsvTransactionRepository;
import com.expensetracker.repository.TransactionRepository;

import java.util.Optional;

public class RepositoryIntegrationTest {

    public static void main(String[] args) {

        // 1. Create new repositories
        CategoryRepository categoryRepository =
                new CsvCategoryRepository();

        TransactionRepository transactionRepository =
                new CsvTransactionRepository(categoryRepository);

        // 2. Search for existing transaction
        Optional<Transaction> result =
                transactionRepository.findById(100);

        // 3. Display result
        if (result.isPresent()) {
            System.out.println("Transaction found!");
            System.out.println(result.get());
        } else {
            System.out.println("Transaction not found!");
        }
    }
}
