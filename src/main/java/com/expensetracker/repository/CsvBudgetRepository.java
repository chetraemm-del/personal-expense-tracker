
package com.expensetracker.repository;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.util.CsvUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvBudgetRepository implements BudgetRepository {

    private static final String HEADER =
            "id,categoryId,amountLimit,spentAmount,month,year";

    private final Path path;
    private final CategoryRepository categoryRepository;

    public CsvBudgetRepository(CategoryRepository categoryRepository) {
        this(Path.of("data/budgets.csv"), categoryRepository);
    }

    public CsvBudgetRepository(
            Path path,
            CategoryRepository categoryRepository
    ) {
        this.path = path;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void add(Budget budget) {
        if (findById(budget.getBudgetId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Budget ID already exists: " + budget.getBudgetId()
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

            CsvUtils.writeRecord(writer, toRow(budget));

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save budget.", e
            );
        }
    }

    @Override
    public void update(Budget budget) {
        List<Budget> budgets = findAll();

        boolean updated = false;

        for (int i = 0; i < budgets.size(); i++) {
            if (budgets.get(i).getBudgetId() == budget.getBudgetId()) {
                budgets.set(i, budget);
                updated = true;
                break;
            }
        }

        if (!updated) {
            throw new IllegalArgumentException(
                    "Budget not found: " + budget.getBudgetId()
            );
        }

        saveAll(budgets);
    }

    @Override
    public void deleteById(int id) {
        List<Budget> budgets = findAll();

        boolean removed = budgets.removeIf(
                budget -> budget.getBudgetId() == id
        );

        if (!removed) {
            throw new IllegalArgumentException(
                    "Budget not found: " + id
            );
        }

        saveAll(budgets);
    }

    @Override
    public Optional<Budget> findById(int id) {
        return findAll().stream()
                .filter(budget -> budget.getBudgetId() == id)
                .findFirst();
    }

    @Override
    public List<Budget> findAll() {
        List<List<String>> records = readRecords();

        if (records.isEmpty()) {
            return new ArrayList<>();
        }

        validateHeader(records.get(0));

        List<Budget> budgets = new ArrayList<>();

        for (int i = 1; i < records.size(); i++) {
            List<String> row = records.get(i);
            int recordNumber = i + 1;

            try {
                if (row.size() != 6) {
                    throw new IllegalArgumentException(
                            "Expected 6 columns."
                    );
                }

                int id = Integer.parseInt(row.get(0));
                int categoryId = Integer.parseInt(row.get(1));
                BigDecimal amountLimit = new BigDecimal(row.get(2));
                BigDecimal spentAmount = new BigDecimal(row.get(3));
                int month = Integer.parseInt(row.get(4));
                int year = Integer.parseInt(row.get(5));

                Category category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Category not found: " + categoryId
                        ));

                Budget budget = new Budget(
                        id, category, amountLimit, month, year
                );

                budget.setSpentAmount(spentAmount);
                budgets.add(budget);

            } catch (RuntimeException e) {
                throw new IllegalStateException(
                        "Invalid budget data in " + path
                                + " at record " + recordNumber + ": " + row,
                        e
                );
            }
        }

        return budgets;
    }

    private List<String> toRow(Budget budget) {
        return List.of(
                String.valueOf(budget.getBudgetId()),
                String.valueOf(budget.getCategory().getCategoryId()),
                budget.getAmountLimit().toPlainString(),
                budget.getSpentAmount().toPlainString(),
                String.valueOf(budget.getMonth()),
                String.valueOf(budget.getYear())
        );
    }

    private List<List<String>> readRecords() {
        try {
            return CsvUtils.readAll(path);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read budgets from " + path, e
            );
        }
    }

    private void validateHeader(List<String> header) {
        if (!header.equals(List.of(
                "id", "categoryId", "amountLimit",
                "spentAmount", "month", "year"
        ))) {
            throw new IllegalStateException(
                    "Invalid budget CSV header in " + path
            );
        }
    }

    private void saveAll(List<Budget> budgets) {
        createParentDirectory();

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        )) {
            writer.write(HEADER);
            writer.newLine();

            for (Budget budget : budgets) {
                CsvUtils.writeRecord(writer, toRow(budget));
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save budgets.", e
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
                    "Failed to create budget directory.", e
            );
        }
    }
}
