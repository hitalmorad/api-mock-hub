package com.apimockhub.workspace;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.apimockhub.constant.ApplicationConstants;
import com.apimockhub.model.MockProject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Manages the workspace file system for Mock Projects.
 * Handles directory creation, configuration file persistence, and OpenAPI file storage.
 */
@Component
public class WorkspaceManager {

    private static final Logger log = LoggerFactory.getLogger(WorkspaceManager.class);

    private final ObjectMapper objectMapper;
    private final Path workspacePath;

    public WorkspaceManager(@Value("${apimockhub.workspace.path}") String workspacePathStr) {
        this.workspacePath = Paths.get(workspacePathStr);
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @PostConstruct
    public void initWorkspace() {
        try {
            Files.createDirectories(workspacePath);
            log.info("Workspace initialized at: {}", workspacePath.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to create workspace directory: {}", e.getMessage());
            throw new WorkspaceException("Unable to initialize workspace directory.");
        }
    }

    /**
     * Create the project folder structure in the workspace.
     */
    public void createProjectStructure(MockProject project, String openApiContent) {
        Path projectDir = getProjectDir(project.getProjectId());

        try {
            Files.createDirectories(projectDir.resolve(ApplicationConstants.OPENAPI_DIR));
            Files.createDirectories(projectDir.resolve(ApplicationConstants.RESPONSES_DIR));

            Path openApiFile = projectDir.resolve(ApplicationConstants.OPENAPI_DIR)
                    .resolve(ApplicationConstants.OPENAPI_FILE);
            Files.writeString(openApiFile, openApiContent);

            saveProjectConfig(project);

            log.info("Project workspace created: {}", projectDir.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to create project structure: {}", e.getMessage());
            throw new WorkspaceException("Failed to create project workspace.");
        }
    }

    /**
     * Save or update the project configuration file.
     */
    public void saveProjectConfig(MockProject project) {
        Path configFile = getProjectDir(project.getProjectId())
                .resolve(ApplicationConstants.CONFIG_FILE);

        try {
            Files.createDirectories(configFile.getParent());
            objectMapper.writeValue(configFile.toFile(), project);
        } catch (IOException e) {
            log.error("Failed to save project config: {}", e.getMessage());
            throw new WorkspaceException("Failed to save project configuration.");
        }
    }

    /**
     * Load a project configuration from its config file.
     */
    public Optional<MockProject> loadProjectConfig(String projectId) {
        Path configFile = getProjectDir(projectId).resolve(ApplicationConstants.CONFIG_FILE);

        if (!Files.exists(configFile)) {
            return Optional.empty();
        }

        try {
            MockProject project = objectMapper.readValue(configFile.toFile(), MockProject.class);
            return Optional.of(project);
        } catch (IOException e) {
            log.error("Failed to read project config for {}: {}", projectId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Load all project configurations from the workspace.
     */
    public List<MockProject> loadAllProjects() {
        List<MockProject> projects = new ArrayList<>();

        if (!Files.exists(workspacePath)) {
            return projects;
        }

        try (Stream<Path> dirs = Files.list(workspacePath)) {
            dirs.filter(Files::isDirectory)
                .forEach(dir -> {
                    Path configFile = dir.resolve(ApplicationConstants.CONFIG_FILE);
                    if (Files.exists(configFile)) {
                        try {
                            MockProject project = objectMapper.readValue(configFile.toFile(), MockProject.class);
                            projects.add(project);
                        } catch (IOException e) {
                            log.warn("Skipping invalid project in {}: {}", dir.getFileName(), e.getMessage());
                        }
                    }
                });
        } catch (IOException e) {
            log.error("Failed to list workspace projects: {}", e.getMessage());
        }

        return projects;
    }

    /**
     * Delete a project directory from the workspace.
     */
    public void deleteProject(String projectId) {
        Path projectDir = getProjectDir(projectId);

        if (!Files.exists(projectDir)) {
            return;
        }

        try {
            deleteDirectoryRecursively(projectDir);
            log.info("Project deleted from workspace: {}", projectId);
        } catch (IOException e) {
            log.error("Failed to delete project {}: {}", projectId, e.getMessage());
            throw new WorkspaceException("Failed to delete project from workspace.");
        }
    }

    /**
     * Check if a project directory exists.
     */
    public boolean projectExists(String projectId) {
        return Files.exists(getProjectDir(projectId).resolve(ApplicationConstants.CONFIG_FILE));
    }

    /**
     * Get the workspace root path.
     */
    public Path getWorkspacePath() {
        return workspacePath;
    }

    /**
     * Get the project directory path.
     */
    public Path getProjectDir(String projectId) {
        return workspacePath.resolve(projectId);
    }

    /**
     * Read the OpenAPI content for a project.
     */
    public Optional<String> readOpenApiContent(String projectId) {
        Path openApiFile = getProjectDir(projectId)
                .resolve(ApplicationConstants.OPENAPI_DIR)
                .resolve(ApplicationConstants.OPENAPI_FILE);

        if (!Files.exists(openApiFile)) {
            return Optional.empty();
        }

        try {
            return Optional.of(Files.readString(openApiFile));
        } catch (IOException e) {
            log.error("Failed to read OpenAPI file for {}: {}", projectId, e.getMessage());
            return Optional.empty();
        }
    }

    private void deleteDirectoryRecursively(Path directory) throws IOException {
        try (Stream<Path> paths = Files.walk(directory)) {
            paths.sorted((a, b) -> b.compareTo(a))
                 .forEach(path -> {
                     try {
                         Files.delete(path);
                     } catch (IOException e) {
                         throw new RuntimeException("Failed to delete: " + path, e);
                     }
                 });
        }
    }
}
