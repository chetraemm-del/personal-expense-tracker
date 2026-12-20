package com.expensetracker.repository;

import com.expensetracker.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvTransactionRepository implements TransactionRepository {

    private final Path path;

    public CsvTransactionRepository() {
        this.path = Path.of("data/transactions.csv");
    }
    @Override
    public void add(Transaction transaction) {
        try(BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND)){
            writer.write(
                    transaction.getId() + "," +
                            transaction.getType() + "," +
                            transaction.getAmount() + "," +
                            transaction.getDescription() + "," +
                            transaction.getDate() + "," +
                            transaction.getCategory().getCategoryId() + "," +
                            transaction.getStatus()
            );
           writer.newLine();
            System.out.println("Writing status: " + transaction.getStatus());

        }catch (IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void update(Transaction transaction) {

    }

    @Override
    public void deleteById(int id) {

    }

    @Override
    public Optional<Transaction> findById(int id) {
        return Optional.empty();
    }

    @Override
    public List<Transaction> findAll()  {
        List<Transaction> transactions = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path)){
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null){
                if (line.isBlank()) {
                    continue;
                }

                String [] data = line.split(",");
                int id = Integer.parseInt(data[0]);

                TransactionType type = TransactionType.valueOf(data[1]);

                double amount = Double.parseDouble(data[2]);

                String description = data[3];

                LocalDate date = LocalDate.parse(data[4]);

                int categoryId = Integer.parseInt(data[5]);

                Category category;

                if (categoryId == 1) {
                    category = new Category(1, "Salary", TransactionType.INCOME);
                } else {
                    category = new Category(2, "Food", TransactionType.EXPENSE);
                }
                System.out.println("Current line: " + line);
                System.out.println("Status value: " + data[6]);
                TransactionStatus status = TransactionStatus.valueOf(data[6]);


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


                transactions.add(transaction);
            }
        }catch (IOException e){
            System.out.println("Error : " + e.getMessage());
        }
        return transactions;
    }

    public static void main() {
        CsvTransactionRepository repository = new CsvTransactionRepository();
        List<Transaction> transactions = repository.findAll();

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }
        Category foodCategory = new Category(
                2, "Food", TransactionType.EXPENSE
        );

        Expense expense = new Expense(
                3, 25.50, "Coffee",
                LocalDate.now(), foodCategory
        );

        System.out.println("Before add: " + expense.getStatus());

        repository.add(expense);

        System.out.println("After add: " + expense.getStatus());

    }
}