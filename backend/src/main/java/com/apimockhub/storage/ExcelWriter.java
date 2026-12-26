package com.apimockhub.storage;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Writes tabular data to an Excel (.xlsx) file.
 * Shared between TestDataService and any future Excel-producing code.
 */
@Component
public class ExcelWriter {

    /**
     * Write records to an Excel file.
     *
     * @param filePath the output file path
     * @param headers  column headers
     * @param records  list of records (each record is a map of header -> value)
     */
    public void write(Path filePath, String[] headers, List<Map<String, String>> records) {
        try (Workbook workbook = new XSSFWorkbook();
             OutputStream out = Files.newOutputStream(filePath)) {

            Sheet sheet = workbook.createSheet("Data");

            // Header row
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            // Data rows
            for (int i = 0; i < records.size(); i++) {
                Row row = sheet.createRow(i + 1);
                Map<String, String> record = records.get(i);
                for (int j = 0; j < headers.length; j++) {
                    String value = record.getOrDefault(headers[j], "");
                    row.createCell(j).setCellValue(value);
                }
            }

            workbook.write(out);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write Excel file: " + filePath.getFileName(), e);
        }
    }
}
