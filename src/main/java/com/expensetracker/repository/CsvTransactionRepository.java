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
    private final CategoryRepository categoryRepository;

    public CsvTransactionRepository(CategoryRepository categoryRepository) {
        this(Path.of("data/transactions.csv"), categoryRepository);
    }

    // Constructor for testing
    public CsvTransactionRepository(
            Path path,
            CategoryRepository categoryRepository
    ) {
        this.path = path;
        this.categoryRepository = categoryRepository;
    }
    @Override
    public void add(Transaction transaction) {
        try(BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND)){
            writer.newLine();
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


        }catch (IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void update(Transaction transaction) {
        List<Transaction> transactions = findAll();
        try(BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)){
            writer.write("id,type,amount,description,date,categoryId,status");
            writer.newLine();
            for(Transaction existingTransaction : transactions){
                if(existingTransaction.getId() == transaction.getId()){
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
                }else{
                    writer.write(
                            existingTransaction.getId() + "," +
                                    existingTransaction.getType() + "," +
                                    existingTransaction.getAmount() + "," +
                                    existingTransaction.getDescription() + "," +
                                    existingTransaction.getDate() + "," +
                                    existingTransaction.getCategory().getCategoryId() + "," +
                                    existingTransaction.getStatus()
                    );
                    writer.newLine();
                }
            }
        }catch (IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(int id) {
        List<Transaction> transactions = findAll();
        try(BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)){
            writer.write("id,type,amount,description,date,categoryId,status");
            writer.newLine();
            for(Transaction transaction : transactions){
                if(transaction.getId() != id){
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
                }
            }


        }catch (IOException e){
            System.out.println("Error: "  + e.getMessage());
        }
    }

    @Override
    public Optional<Transaction> findById(int id) {
        List<Transaction> transactions = new ArrayList<>();
        transactions = findAll();

        for(Transaction transaction : transactions){
            if( transaction.getId() == id){

                return Optional.of(transaction);
            }
        }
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

                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Category not found with ID: " + categoryId
                        ));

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

    public static void main(String[] args) {
        CategoryRepository categoryRepository = new CsvCategoryRepository();

        CsvTransactionRepository repository =
                new CsvTransactionRepository(categoryRepository);

        Optional<Transaction> result = repository.findById(100);

        System.out.println(result.isPresent());
    }
}