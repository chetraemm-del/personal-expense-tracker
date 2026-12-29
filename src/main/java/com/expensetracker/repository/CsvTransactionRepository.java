
package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.model.Income;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionStatus;
import com.expensetracker.model.TransactionType;
import com.expensetracker.util.CsvUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvTransactionRepository implements TransactionRepository {

    private static final String HEADER =
            "id,type,amount,description,date,categoryId,status";

    private final Path path;
    private final CategoryRepository categoryRepository;

    public CsvTransactionRepository(CategoryRepository categoryRepository) {
        this(Path.of("data/transactions.csv"), categoryRepository);
    }

    public CsvTransactionRepository(
            Path path,
            CategoryRepository categoryRepository
    ) {
        this.path = path;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void add(Transaction transaction) {
        if (findById(transaction.getTransactionId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Transaction ID already exists: "
                            + transaction.getTransactionId()
            );
        }

        createParentDirectory();

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )) {
            if (Files.size(path) == 0) {
                writer.write(HEADER);
                writer.newLine();
            }

            CsvUtils.writeRecord(writer, toRow(transaction));

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save transaction.", e
            );
        }
    }

    @Override
    public void update(Transaction transaction) {
        List<Transaction> transactions = findAll();

        boolean updated = false;

        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getTransactionId()
                    == transaction.getTransactionId()) {
                transactions.set(i, transaction);
                updated = true;
                break;
            }
        }

        if (!updated) {
            throw new IllegalArgumentException(
                    "Transaction not found: "
                            + transaction.getTransactionId()
            );
        }

        saveAll(transactions);
    }

    @Override
    public void deleteById(int id) {
        List<Transaction> transactions = findAll();

        boolean removed = transactions.removeIf(
                transaction -> transaction.getTransactionId() == id
        );

        if (!removed) {
            throw new IllegalArgumentException(
                    "Transaction not found: " + id
            );
        }

        saveAll(transactions);
    }

    @Override
    public Optional<Transaction> findById(int id) {
        return findAll().stream()
                .filter(transaction ->
                        transaction.getTransactionId() == id)
                .findFirst();
    }

    @Override
    public List<Transaction> findAll() {
        List<List<String>> records = readRecords();

        if (records.isEmpty()) {
            return new ArrayList<>();
        }

        validateHeader(records.get(0));

        List<Transaction> transactions = new ArrayList<>();

        for (int i = 1; i < records.size(); i++) {
            List<String> row = records.get(i);
            int recordNumber = i + 1;

            try {
                if (row.size() != 7) {
                    throw new IllegalArgumentException(
                            "Expected 7 columns."
                    );
                }

                int id = Integer.parseInt(row.get(0));
                TransactionType type =
                        TransactionType.valueOf(row.get(1));
                BigDecimal amount = new BigDecimal(row.get(2));
                String description = row.get(3);
                LocalDate date = LocalDate.parse(row.get(4));
                int categoryId = Integer.parseInt(row.get(5));
                TransactionStatus status =
                        TransactionStatus.valueOf(row.get(6));

                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Category not found: " + categoryId
                        ));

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

            } catch (RuntimeException e) {
                throw new IllegalStateException(
                        "Invalid transaction data in " + path
                                + " at record " + recordNumber + ": " + row,
                        e
                );
            }
        }

        return transactions;
    }

    private List<String> toRow(Transaction transaction) {
        return List.of(
                String.valueOf(transaction.getTransactionId()),
                transaction.getType().name(),
                transaction.getAmount().toPlainString(),
                transaction.getDescription(),
                transaction.getDate().toString(),
                String.valueOf(transaction.getCategory().getCategoryId()),
                transaction.getStatus().name()
        );
    }

    private List<List<String>> readRecords() {
        try {
            return CsvUtils.readAll(path);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read transactions from " + path, e
            );
        }
    }

    private void validateHeader(List<String> header) {
        if (!header.equals(List.of(
                "id", "type", "amount", "description",
                "date", "categoryId", "status"
        ))) {
            throw new IllegalStateException(
                    "Invalid transaction CSV header in " + path
            );
        }
    }

    private void saveAll(List<Transaction> transactions) {
        createParentDirectory();

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        )) {
            writer.write(HEADER);
            writer.newLine();

            for (Transaction transaction : transactions) {
                CsvUtils.writeRecord(writer, toRow(transaction));
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save transactions.", e
            );
        }
    }

    private void createParentDirectory() {
        try {
            Path parent = path.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to create transaction directory.", e
            );
        }
    }
}
