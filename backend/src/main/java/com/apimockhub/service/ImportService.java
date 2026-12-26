package com.apimockhub.service;

import com.apimockhub.dto.OpenApiImportResult;
import com.apimockhub.parser.OpenApiParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Handles the OpenAPI file upload and delegates parsing.
 */
@Service
public class ImportService {

    private static final Logger log = LoggerFactory.getLogger(ImportService.class);

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("yaml", "yml", "json");

    private final OpenApiParser openApiParser;

    public ImportService(OpenApiParser openApiParser) {
        this.openApiParser = openApiParser;
    }

    /**
     * Process an uploaded OpenAPI specification file.
     *
     * @param file the uploaded multipart file
     * @return parsed import result
     * @throws IllegalArgumentException if the file is invalid
     */
    public OpenApiImportResult importOpenApi(MultipartFile file) {
        validateFile(file);

        String content = readFileContent(file);
        log.info("Importing OpenAPI file: {}", file.getOriginalFilename());

        return openApiParser.parse(content);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload an OpenAPI specification file.");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Uploaded file must have a valid filename.");
        }

        String extension = getFileExtension(filename);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Unsupported file format. Please upload a .yaml, .yml or .json file.");
        }
    }

    private String readFileContent(MultipartFile file) {
        try {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalArgumentException("Unable to read uploaded file. Please try again.");
        }
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot < 0) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }
}
