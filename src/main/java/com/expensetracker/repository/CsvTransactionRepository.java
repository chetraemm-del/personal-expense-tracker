package com.expensetracker.repository;

import com.expensetracker.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CsvTransactionRepository implements TransactionRepository {

    private static final String HEADER =
            "id,type,amount,description,date,categoryId,status";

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
        this.path = Objects.requireNonNull(
                path,
                "File path cannot be null."
        );

        this.categoryRepository = Objects.requireNonNull(
                categoryRepository,
                "CategoryRepository cannot be null."
        );
    }

    // ==========================================
    // Helper Methods
    // ==========================================

    private void createParentDirectory() throws IOException {
        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private void writeHeader(BufferedWriter writer) throws IOException {
        writer.write(HEADER);
        writer.newLine();
    }

    private void writeTransaction(
            BufferedWriter writer,
            Transaction transaction
    ) throws IOException {

        writer.write(
                transaction.getId() + "," +
                        transaction.getType() + "," +
                        transaction.getAmount().toPlainString() + "," +
                        transaction.getDescription() + "," +
                        transaction.getDate() + "," +
                        transaction.getCategory().getCategoryId() + "," +
                        transaction.getStatus()
        );

        writer.newLine();
    }

    private int findIndexById(List<Transaction> transactions, int id) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == id) {
                return i;
            }
        }

        return -1;
    }

    // ==========================================
    // Add Transaction
    // ==========================================

    @Override
    public void add(Transaction transaction) {

        Objects.requireNonNull(
                transaction,
                "Transaction cannot be null."
        );

        if (findById(transaction.getId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Transaction ID already exists: " + transaction.getId()
            );
        }

        try {
            createParentDirectory();

            boolean fileExists = Files.exists(path);
            boolean isEmpty = !fileExists || Files.size(path) == 0;

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            )) {

                if (isEmpty) {
                    writeHeader(writer);
                }

                writeTransaction(writer, transaction);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to add transaction.",
                    e
            );
        }
    }

    // ==========================================
    // Update Transaction
    // ==========================================

    @Override
    public void update(Transaction transaction) {

        Objects.requireNonNull(
                transaction,
                "Transaction cannot be null."
        );

        List<Transaction> transactions = findAll();

        int index = findIndexById(
                transactions,
                transaction.getId()
        );

        if (index == -1) {
            throw new IllegalArgumentException(
                    "Transaction not found with ID: " + transaction.getId()
            );
        }

        transactions.set(index, transaction);

        saveAll(transactions);
    }

    // ==========================================
    // Delete Transaction
    // ==========================================

    @Override
    public void deleteById(int id) {

        List<Transaction> transactions = findAll();

        transactions.removeIf(transaction ->
                transaction.getId() == id
        );

        saveAll(transactions);
    }

    // ==========================================
    // Find Transaction By ID
    // ==========================================

    @Override
    public Optional<Transaction> findById(int id) {

        return findAll().stream()
                .filter(transaction ->
                        transaction.getId() == id
                )
                .findFirst();
    }

    // ==========================================
    // Find All Transactions
    // ==========================================

    @Override
    public List<Transaction> findAll() {

        List<Transaction> transactions = new ArrayList<>();

        if (!Files.exists(path)) {
            return transactions;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {

            reader.readLine(); // Skip header

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != 7) {
                    throw new IllegalArgumentException(
                            "Invalid transaction CSV row: " + line
                    );
                }

                int id = Integer.parseInt(data[0]);

                TransactionType type =
                        TransactionType.valueOf(data[1]);

                BigDecimal amount =
                        new BigDecimal(data[2]);

                String description = data[3];

                LocalDate date =
                        LocalDate.parse(data[4]);

                int categoryId =
                        Integer.parseInt(data[5]);

                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Category not found with ID: " + categoryId
                        ));

                TransactionStatus status =
                        TransactionStatus.valueOf(data[6]);

                Transaction transaction;

                if (type == TransactionType.INCOME) {

                    transaction = new Income(
                            id,
                            amount,
                            description,
                            date,
                            category
                    );

                } else {

                    transaction = new Expense(
                            id,
                            amount,
                            description,
                            date,
                            category
                    );
                }

                transaction.setStatus(status);

                transactions.add(transaction);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read transactions.",
                    e
            );
        }

        return transactions;
    }

    // ==========================================
    // Save All Transactions
    // ==========================================

    private void saveAll(List<Transaction> transactions) {

        try {
            createParentDirectory();

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            )) {

                writeHeader(writer);

                for (Transaction transaction : transactions) {
                    writeTransaction(writer, transaction);
                }
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save transactions.",
                    e
            );
        }
    }
}