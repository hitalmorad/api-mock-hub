package com.apimockhub.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.apimockhub.constant.ApplicationConstants;
import com.apimockhub.model.MockProject;
import com.apimockhub.model.ResponseSource;
import com.apimockhub.workspace.WorkspaceManager;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Loads response data from the project's responses folder.
 * Supports Excel (.xlsx), CSV, and JSON Repository.
 */
@Component
public class ResponseLoader {

    private static final Logger log = LoggerFactory.getLogger(ResponseLoader.class);

    private final WorkspaceManager workspaceManager;
    private final ObjectMapper objectMapper;

    public ResponseLoader(WorkspaceManager workspaceManager) {
        this.workspaceManager = workspaceManager;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Load a response for the given lookup value from the project's response data.
     *
     * @return the JSON response as a string, or empty if not found
     */
    public Optional<String> loadResponse(MockProject project, String lookupValue) {
        ResponseSource source = project.getResponseSource();

        return switch (source) {
            case JSON -> loadFromJson(project, lookupValue);
            case EXCEL -> loadFromExcel(project, lookupValue);
            case CSV -> loadFromCsv(project, lookupValue);
        };
    }

    /**
     * Load all responses from the project's response data as a JSON array.
     * Used when a GET or POST collection request does not include a lookup value.
     *
     * @return a JSON array string containing all records, or empty if no data files exist
     */
    public Optional<String> loadAllResponses(MockProject project) {
        ResponseSource source = project.getResponseSource();

        return switch (source) {
            case JSON -> loadAllFromJson(project);
            case EXCEL -> loadAllFromExcel(project);
            case CSV -> loadAllFromCsv(project);
        };
    }

    /**
     * JSON Repository: look for a file named {lookupValue}.json
     */
    private Optional<String> loadFromJson(MockProject project, String lookupValue) {
        Path responsesDir = getResponsesDir(project);
        Path jsonFile = responsesDir.resolve(lookupValue + ".json");

        if (!Files.exists(jsonFile)) {
            log.debug("JSON file not found: {}", jsonFile);
            return Optional.empty();
        }

        try {
            String content = Files.readString(jsonFile);
            return Optional.of(content);
        } catch (IOException e) {
            log.error("Failed to read JSON file {}: {}", jsonFile, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Excel: find the row where the lookup field column matches the lookup value.
     * Converts the matching row to a JSON object.
     */
    private Optional<String> loadFromExcel(MockProject project, String lookupValue) {
        Path responsesDir = getResponsesDir(project);
        Optional<Path> excelFile = findFileWithExtension(responsesDir, "xlsx");

        if (excelFile.isEmpty()) {
            log.debug("No Excel file found in {}", responsesDir);
            return Optional.empty();
        }

        try (Workbook workbook = WorkbookFactory.create(excelFile.get().toFile())) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            if (headerRow == null) {
                return Optional.empty();
            }

            // Find the column index for the lookup field
            int lookupColumnIndex = findColumnIndex(headerRow, project.getLookupField());
            if (lookupColumnIndex < 0) {
                log.debug("Lookup field '{}' not found in Excel headers", project.getLookupField());
                return Optional.empty();
            }

            // Search for the matching row
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String cellValue = getCellValueAsString(row.getCell(lookupColumnIndex));
                if (lookupValue.equals(cellValue)) {
                    return Optional.of(rowToJson(headerRow, row));
                }
            }

            return Optional.empty();
        } catch (IOException e) {
            log.error("Failed to read Excel file: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * CSV: find the row where the lookup field column matches the lookup value.
     * Converts the matching row to a JSON object.
     */
    private Optional<String> loadFromCsv(MockProject project, String lookupValue) {
        Path responsesDir = getResponsesDir(project);
        Optional<Path> csvFile = findFileWithExtension(responsesDir, "csv");

        if (csvFile.isEmpty()) {
            log.debug("No CSV file found in {}", responsesDir);
            return Optional.empty();
        }

        try (Reader reader = Files.newBufferedReader(csvFile.get());
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build()
                     .parse(reader)) {

            String lookupField = project.getLookupField();

            for (CSVRecord record : parser) {
                String value = record.get(lookupField);
                if (lookupValue.equals(value)) {
                    return Optional.of(csvRecordToJson(record));
                }
            }

            return Optional.empty();
        } catch (IOException | IllegalArgumentException e) {
            log.error("Failed to read CSV file: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private int findColumnIndex(Row headerRow, String columnName) {
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell != null && columnName.equals(cell.getStringCellValue().trim())) {
                return i;
            }
        }
        return -1;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                double numValue = cell.getNumericCellValue();
                if (numValue == Math.floor(numValue)) {
                    yield String.valueOf((long) numValue);
                }
                yield String.valueOf(numValue);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }

    private Optional<String> loadAllFromJson(MockProject project) {
        Path responsesDir = getResponsesDir(project);
        if (!Files.exists(responsesDir)) {
            return Optional.empty();
        }

        List<Path> jsonFiles;
        try (Stream<Path> paths = Files.list(responsesDir)) {
            jsonFiles = paths.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .toList();
        } catch (IOException e) {
            log.error("Failed to list JSON files in {}: {}", responsesDir, e.getMessage());
            return Optional.empty();
        }

        if (jsonFiles.isEmpty()) {
            return Optional.empty();
        }

        ArrayNode array = objectMapper.createArrayNode();
        for (Path jsonFile : jsonFiles) {
            try {
                JsonNode node = objectMapper.readTree(Files.readString(jsonFile));
                array.add(node);
            } catch (IOException e) {
                log.warn("Skipping unreadable JSON file {}: {}", jsonFile, e.getMessage());
            }
        }

        return Optional.of(array.toString());
    }

    private Optional<String> loadAllFromExcel(MockProject project) {
        Path responsesDir = getResponsesDir(project);
        Optional<Path> excelFile = findFileWithExtension(responsesDir, "xlsx");

        if (excelFile.isEmpty()) {
            log.debug("No Excel file found in {}", responsesDir);
            return Optional.empty();
        }

        try (Workbook workbook = WorkbookFactory.create(excelFile.get().toFile())) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            if (headerRow == null) {
                return Optional.empty();
            }

            ArrayNode array = objectMapper.createArrayNode();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowBlank(headerRow, row)) {
                    continue;
                }
                array.add(rowToObjectNode(headerRow, row));
            }

            return Optional.of(array.toString());
        } catch (IOException e) {
            log.error("Failed to read Excel file: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<String> loadAllFromCsv(MockProject project) {
        Path responsesDir = getResponsesDir(project);
        Optional<Path> csvFile = findFileWithExtension(responsesDir, "csv");

        if (csvFile.isEmpty()) {
            log.debug("No CSV file found in {}", responsesDir);
            return Optional.empty();
        }

        try (Reader reader = Files.newBufferedReader(csvFile.get());
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build()
                     .parse(reader)) {

            ArrayNode array = objectMapper.createArrayNode();
            for (CSVRecord record : parser) {
                array.add(csvRecordToObjectNode(record));
            }

            return Optional.of(array.toString());
        } catch (IOException | IllegalArgumentException e) {
            log.error("Failed to read CSV file: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private boolean isRowBlank(Row headerRow, Row dataRow) {
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            if (!getCellValueAsString(dataRow.getCell(i)).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private String rowToJson(Row headerRow, Row dataRow) {
        return rowToObjectNode(headerRow, dataRow).toString();
    }

    private ObjectNode rowToObjectNode(Row headerRow, Row dataRow) {
        ObjectNode node = objectMapper.createObjectNode();

        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell headerCell = headerRow.getCell(i);
            if (headerCell == null) continue;

            String fieldName = headerCell.getStringCellValue().trim();
            Cell dataCell = dataRow.getCell(i);
            String value = getCellValueAsString(dataCell);

            node.put(fieldName, value);
        }

        return node;
    }

    private String csvRecordToJson(CSVRecord record) {
        return csvRecordToObjectNode(record).toString();
    }

    private ObjectNode csvRecordToObjectNode(CSVRecord record) {
        ObjectNode node = objectMapper.createObjectNode();

        for (String header : record.getParser().getHeaderNames()) {
            node.put(header, record.get(header));
        }

        return node;
    }

    private Optional<Path> findFileWithExtension(Path directory, String extension) {
        if (!Files.exists(directory)) {
            return Optional.empty();
        }

        try (Stream<Path> paths = Files.list(directory)) {
            return paths.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith("." + extension))
                    .findFirst();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private Path getResponsesDir(MockProject project) {
        return workspaceManager.getProjectDir(project.getProjectId())
                .resolve(ApplicationConstants.RESPONSES_DIR);
    }
}
