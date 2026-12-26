package com.apimockhub.service;

import com.apimockhub.constant.ApplicationConstants;
import com.apimockhub.exception.ProjectNotFoundException;
import com.apimockhub.model.ResponseSource;
import com.apimockhub.workspace.WorkspaceManager;
import com.apimockhub.workspace.WorkspaceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Handles response data file upload, validation, and listing for projects.
 */
@Service
public class ResponseDataService {

    private static final Logger log = LoggerFactory.getLogger(ResponseDataService.class);

    private static final Set<String> EXCEL_EXTENSIONS = Set.of("xlsx");
    private static final Set<String> CSV_EXTENSIONS = Set.of("csv");
    private static final Set<String> JSON_EXTENSIONS = Set.of("json");

    private final WorkspaceManager workspaceManager;

    public ResponseDataService(WorkspaceManager workspaceManager) {
        this.workspaceManager = workspaceManager;
    }

    /**
     * Upload response data files to a project's responses folder.
     */
    public List<String> uploadResponseData(String projectId, MultipartFile[] files, ResponseSource responseSource) {
        validateProjectExists(projectId);
        validateFiles(files, responseSource);

        Path responsesDir = getResponsesDir(projectId);
        List<String> uploadedFiles = new ArrayList<>();

        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename();
            if (filename == null || filename.isBlank()) {
                continue;
            }

            Path targetPath = responsesDir.resolve(filename);
            try {
                Files.write(targetPath, file.getBytes());
                uploadedFiles.add(filename);
                log.info("Uploaded response file: {} for project {}", filename, projectId);
            } catch (IOException e) {
                log.error("Failed to save file {}: {}", filename, e.getMessage());
                throw new WorkspaceException("Failed to save file: " + filename);
            }
        }

        return uploadedFiles;
    }

    /**
     * List all response data files for a project.
     */
    public List<String> listResponseFiles(String projectId) {
        validateProjectExists(projectId);

        Path responsesDir = getResponsesDir(projectId);
        List<String> files = new ArrayList<>();

        if (!Files.exists(responsesDir)) {
            return files;
        }

        try (Stream<Path> paths = Files.list(responsesDir)) {
            paths.filter(Files::isRegularFile)
                 .map(path -> path.getFileName().toString())
                 .forEach(files::add);
        } catch (IOException e) {
            log.error("Failed to list response files for {}: {}", projectId, e.getMessage());
        }

        return files;
    }

    /**
     * Delete a specific response data file.
     */
    public void deleteResponseFile(String projectId, String filename) {
        validateProjectExists(projectId);

        Path filePath = getResponsesDir(projectId).resolve(filename);
        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("File not found: " + filename);
        }

        try {
            Files.delete(filePath);
            log.info("Deleted response file: {} from project {}", filename, projectId);
        } catch (IOException e) {
            log.error("Failed to delete file {}: {}", filename, e.getMessage());
            throw new WorkspaceException("Failed to delete file: " + filename);
        }
    }

    private void validateProjectExists(String projectId) {
        if (!workspaceManager.projectExists(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }
    }

    private void validateFiles(MultipartFile[] files, ResponseSource responseSource) {
        if (files == null || files.length == 0) {
            throw new IllegalArgumentException("Please upload at least one response data file.");
        }

        Set<String> allowedExtensions = getAllowedExtensions(responseSource);

        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("Uploaded file is empty.");
            }

            String filename = file.getOriginalFilename();
            if (filename == null || filename.isBlank()) {
                throw new IllegalArgumentException("Uploaded file must have a valid filename.");
            }

            String extension = getFileExtension(filename).toLowerCase();
            if (!allowedExtensions.contains(extension)) {
                throw new IllegalArgumentException(
                        "Invalid file type: " + filename + ". Expected: " + formatAllowed(responseSource));
            }
        }
    }

    private Set<String> getAllowedExtensions(ResponseSource responseSource) {
        return switch (responseSource) {
            case EXCEL -> EXCEL_EXTENSIONS;
            case CSV -> CSV_EXTENSIONS;
            case JSON -> JSON_EXTENSIONS;
        };
    }

    private String formatAllowed(ResponseSource responseSource) {
        return switch (responseSource) {
            case EXCEL -> ".xlsx";
            case CSV -> ".csv";
            case JSON -> ".json";
        };
    }

    private Path getResponsesDir(String projectId) {
        return workspaceManager.getProjectDir(projectId).resolve(ApplicationConstants.RESPONSES_DIR);
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot < 0) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }
}
