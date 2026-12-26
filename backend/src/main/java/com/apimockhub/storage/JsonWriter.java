package com.apimockhub.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * Writes JSON data to individual files.
 * Shared between TestDataService and any future JSON-producing code.
 */
@Component
public class JsonWriter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Write a single record to a JSON file with pretty printing.
     *
     * @param filePath the output file path
     * @param record   the data to write
     */
    public void write(Path filePath, Map<String, Object> record) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(filePath.toFile(), record);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write JSON file: " + filePath.getFileName(), e);
        }
    }
}
