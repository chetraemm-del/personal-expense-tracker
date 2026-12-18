package com.expensetracker.storage;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class BufferedWriterDemo {
    public static void main(String[] args) {
        Path path = Path.of("data/transactions.csv");

        try (
                BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {

            writer.write("id,type,amount,description");
            writer.newLine();

            writer.write("3,INCOME,700,Monthly Salary");
            writer.newLine();

            writer.write("4,EXPENSE,70,Food");

        } catch ( IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
