
package com.expensetracker.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PushbackReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CsvUtils {

    private CsvUtils() {
    }

    public static List<List<String>> readAll(Path path) throws IOException {
        List<List<String>> records = new ArrayList<>();

        if (!Files.exists(path) || Files.size(path) == 0) {
            return records;
        }

        try (Reader fileReader = Files.newBufferedReader(path);
             PushbackReader reader = new PushbackReader(fileReader, 1)) {

            List<String> record = new ArrayList<>();
            StringBuilder field = new StringBuilder();

            boolean insideQuotes = false;
            boolean fieldStarted = false;
            int current;

            while ((current = reader.read()) != -1) {
                char ch = (char) current;

                if (insideQuotes) {
                    if (ch == '"') {
                        int next = reader.read();

                        if (next == '"') {
                            field.append('"');
                        } else {
                            insideQuotes = false;

                            if (next != -1) {
                                reader.unread(next);
                            }
                        }
                    } else {
                        field.append(ch);
                    }

                    continue;
                }

                if (ch == '"' && !fieldStarted) {
                    insideQuotes = true;
                    fieldStarted = true;
                } else if (ch == ',') {
                    record.add(field.toString());
                    field.setLength(0);
                    fieldStarted = false;
                } else if (ch == '\n' || ch == '\r') {
                    record.add(field.toString());
                    records.add(record);

                    record = new ArrayList<>();
                    field.setLength(0);
                    fieldStarted = false;

                    if (ch == '\r') {
                        int next = reader.read();

                        if (next != '\n' && next != -1) {
                            reader.unread(next);
                        }
                    }
                } else {
                    field.append(ch);
                    fieldStarted = true;
                }
            }

            if (insideQuotes) {
                throw new IOException("Unclosed quoted field in CSV file: " + path);
            }

            if (fieldStarted || !field.isEmpty() || !record.isEmpty()) {
                record.add(field.toString());
                records.add(record);
            }
        }

        return records;
    }

    public static void writeRecord(
            BufferedWriter writer,
            List<String> fields
    ) throws IOException {

        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                writer.write(",");
            }

            writer.write(escape(fields.get(i)));
        }

        writer.newLine();
    }

    private static String escape(String value) {
        if (value == null) {
            value = "";
        }

        boolean needsQuotes =
                value.contains(",")
                        || value.contains("\"")
                        || value.contains("\n")
                        || value.contains("\r");

        if (!needsQuotes) {
            return value;
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
