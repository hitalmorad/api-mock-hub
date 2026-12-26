package com.apimockhub.storage;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Writes tabular data to a CSV file.
 * Shared between TestDataService and any future CSV-producing code.
 */
@Component
public class CsvWriter {

    /**
     * Write records to a CSV file.
     *
     * @param filePath the output file path
     * @param headers  column headers
     * @param records  list of records (each record is a map of header -> value)
     */
    public void write(Path filePath, String[] headers, List<Map<String, String>> records) {
        try (OutputStreamWriter writer = new OutputStreamWriter(
                Files.newOutputStream(filePath), StandardCharsets.UTF_8);
             CSVPrinter printer = CSVFormat.DEFAULT.builder()
                     .setHeader(headers)
                     .build()
                     .print(writer)) {

            for (Map<String, String> record : records) {
                String[] values = new String[headers.length];
                for (int i = 0; i < headers.length; i++) {
                    values[i] = record.getOrDefault(headers[i], "");
                }
                printer.printRecord((Object[]) values);
            }

            printer.flush();
        } catch (IOException e) {
            throw new RuntimeException("Failed to write CSV file: " + filePath.getFileName(), e);
        }
    }
}
