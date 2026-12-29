
package com.expensetracker.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvUtilsTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldReadSimpleCsvRecord() throws IOException {
        Path file = tempDir.resolve("simple.csv");

        Files.writeString(file,
                "1,Food,EXPENSE\n");

        List<List<String>> records = CsvUtils.readAll(file);

        assertEquals(1, records.size());
        assertEquals(
                List.of("1", "Food", "EXPENSE"),
                records.get(0)
        );
    }

    @Test
    void shouldReadLegacyUnquotedCsv() throws IOException {
        Path file = tempDir.resolve("legacy.csv");

        Files.writeString(file,
                "id,name,type\n1,Food,EXPENSE\n");

        List<List<String>> records = CsvUtils.readAll(file);

        assertEquals(2, records.size());
        assertEquals(
                List.of("1", "Food", "EXPENSE"),
                records.get(1)
        );
    }

    @Test
    void shouldReadCommaInsideQuotedField() throws IOException {
        Path file = tempDir.resolve("comma.csv");

        Files.writeString(file,
                "1,\"Food, Drinks\",EXPENSE\n");

        List<List<String>> records = CsvUtils.readAll(file);

        assertEquals("Food, Drinks", records.get(0).get(1));
    }

    @Test
    void shouldReadEscapedDoubleQuotes() throws IOException {
        Path file = tempDir.resolve("quotes.csv");

        Files.writeString(file,
                "1,\"Bought \"\"Java\"\" book\",2026\n");

        List<List<String>> records = CsvUtils.readAll(file);

        assertEquals(
                "Bought \"Java\" book",
                records.get(0).get(1)
        );
    }

    @Test
    void shouldReadNewlineInsideQuotedField() throws IOException {
        Path file = tempDir.resolve("newline.csv");

        Files.writeString(file,
                "1,\"First line\nSecond line\",EXPENSE\n");

        List<List<String>> records = CsvUtils.readAll(file);

        assertEquals(1, records.size());
        assertEquals(
                "First line\nSecond line",
                records.get(0).get(1)
        );
    }

    @Test
    void shouldWriteAndReadSpecialCharacters() throws IOException {
        Path file = tempDir.resolve("write.csv");

        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            CsvUtils.writeRecord(writer, List.of(
                    "1",
                    "Food, Drinks",
                    "Bought \"Java\" book",
                    "First line\nSecond line"
            ));
        }

        List<List<String>> records = CsvUtils.readAll(file);

        assertEquals(1, records.size());
        assertEquals(
                List.of(
                        "1",
                        "Food, Drinks",
                        "Bought \"Java\" book",
                        "First line\nSecond line"
                ),
                records.get(0)
        );
    }

    @Test
    void shouldReturnEmptyListForEmptyFile() throws IOException {
        Path file = tempDir.resolve("empty.csv");

        Files.createFile(file);

        assertTrue(CsvUtils.readAll(file).isEmpty());
    }

    @Test
    void shouldReturnEmptyListForMissingFile() throws IOException {
        Path file = tempDir.resolve("missing.csv");

        assertTrue(CsvUtils.readAll(file).isEmpty());
    }

    @Test
    void shouldThrowExceptionForUnclosedQuotes() throws IOException {
        Path file = tempDir.resolve("invalid.csv");

        Files.writeString(file, "1,\"Unclosed field\n");

        assertThrows(
                IOException.class,
                () -> CsvUtils.readAll(file)
        );
    }

    @Test
    void shouldRejectCharactersAfterClosingQuote() throws IOException {
        Path file = tempDir.resolve("invalid-quote.csv");

        Files.writeString(file, "1,\"Food\"Invalid,EXPENSE\n");

        assertThrows(
                IOException.class,
                () -> CsvUtils.readAll(file)
        );
    }

    @Test
    void shouldRejectQuoteInsideUnquotedField() throws IOException {
        Path file = tempDir.resolve("invalid-quote.csv");

        Files.writeString(file, "1,Food\"Drinks,EXPENSE\n");

        assertThrows(
                IOException.class,
                () -> CsvUtils.readAll(file)
        );
    }

    @Test
    void shouldReadEmptyFields() throws IOException {
        Path file = tempDir.resolve("empty-fields.csv");

        Files.writeString(file, "1,,EXPENSE\n");

        List<List<String>> records = CsvUtils.readAll(file);

        assertEquals(
                List.of("1", "", "EXPENSE"),
                records.get(0)
        );
    }

}
