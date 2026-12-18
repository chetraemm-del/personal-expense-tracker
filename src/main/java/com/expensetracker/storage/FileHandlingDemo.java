package com.expensetracker.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileHandlingDemo {
    public static void main(String[] args) {
        Path path = Path.of("data/transactions.csv");

        try {
            Files.createDirectories(path.getParent());
            if(Files.notExists(path)){
                Files.createFile(path);
            }
            System.out.println("File created successfully.");
        }catch (IOException e){
            System.out.println("Error: " +  e.getMessage());
        }
    }
}
