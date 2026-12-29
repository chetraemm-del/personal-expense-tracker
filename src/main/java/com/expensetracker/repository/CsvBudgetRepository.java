
package com.expensetracker.repository;

import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CsvBudgetRepository implements BudgetRepository {

    private static final String HEADER =
            "id,categoryId,amountLimit,spentAmount,month,year";

    private final Path path;
    private final CategoryRepository categoryRepository;

    public CsvBudgetRepository(CategoryRepository categoryRepository) {
        this(Path.of("data/budgets.csv"), categoryRepository);
    }

    // Constructor for testing
    public CsvBudgetRepository(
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

    private void writeBudget(
            BufferedWriter writer,
            Budget budget
    ) throws IOException {

        writer.write(
                budget.getBudgetId() + "," +
                        budget.getCategory().getCategoryId() + "," +
                        budget.getAmountLimit().toPlainString() + "," +
                        budget.getSpentAmount().toPlainString() + "," +
                        budget.getMonth() + "," +
                        budget.getYear()
        );

        writer.newLine();
    }

    private int findIndexById(List<Budget> budgets, int id) {
        for (int i = 0; i < budgets.size(); i++) {
            if (budgets.get(i).getBudgetId() == id) {
                return i;
            }
        }

        return -1;
    }

    // ==========================================
    // Add Budget
    // ==========================================

    @Override
    public void add(Budget budget) {

        Objects.requireNonNull(
                budget,
                "Budget cannot be null."
        );

        if (findById(budget.getBudgetId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Budget ID already exists: " + budget.getBudgetId()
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

                writeBudget(writer, budget);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to add budget.",
                    e
            );
        }
    }

    // ==========================================
    // Update Budget
    // ==========================================

    @Override
    public void update(Budget budget) {

        Objects.requireNonNull(
                budget,
                "Budget cannot be null."
        );

        List<Budget> budgets = findAll();

        int index = findIndexById(
                budgets,
                budget.getBudgetId()
        );

        if (index == -1) {
            throw new IllegalArgumentException(
                    "Budget not found with ID: " + budget.getBudgetId()
            );
        }

        budgets.set(index, budget);

        saveAll(budgets);
    }

    // ==========================================
    // Delete Budget
    // ==========================================

    @Override
    public void deleteById(int id) {

        List<Budget> budgets = findAll();

        budgets.removeIf(budget ->
                budget.getBudgetId() == id
        );

        saveAll(budgets);
    }

    // ==========================================
    // Find Budget By ID
    // ==========================================

    @Override
    public Optional<Budget> findById(int id) {

        return findAll().stream()
                .filter(budget ->
                        budget.getBudgetId() == id
                )
                .findFirst();
    }

    // ==========================================
    // Find All Budgets
    // ==========================================

    @Override
    public List<Budget> findAll() {

        List<Budget> budgets = new ArrayList<>();

        if (!Files.exists(path)) {
            return budgets;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {

            reader.readLine(); // Skip header

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != 6) {
                    throw new IllegalArgumentException(
                            "Invalid budget CSV row: " + line
                    );
                }

                int id = Integer.parseInt(data[0]);

                int categoryId = Integer.parseInt(data[1]);

                BigDecimal amountLimit =
                        new BigDecimal(data[2]);

                BigDecimal spentAmount =
                        new BigDecimal(data[3]);

                int month = Integer.parseInt(data[4]);

                int year = Integer.parseInt(data[5]);

                Category category = categoryRepository
                        .findById(categoryId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Category not found with ID: " + categoryId
                        ));

                Budget budget = new Budget(
                        id,
                        category,
                        amountLimit,
                        month,
                        year
                );

                budget.setSpentAmount(spentAmount);

                budgets.add(budget);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to read budgets.",
                    e
            );
        }

        return budgets;
    }

    // ==========================================
    // Save All Budgets
    // ==========================================

    private void saveAll(List<Budget> budgets) {

        try {
            createParentDirectory();

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            )) {

                writeHeader(writer);

                for (Budget budget : budgets) {
                    writeBudget(writer, budget);
                }
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save budgets.",
                    e
            );
        }
    }
}
