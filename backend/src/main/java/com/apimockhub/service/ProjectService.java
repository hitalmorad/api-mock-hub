package com.apimockhub.service;

import com.apimockhub.constant.ApplicationConstants;
import com.apimockhub.dto.CreateProjectRequest;
import com.apimockhub.dto.ProjectSummary;
import com.apimockhub.dto.UpdateProjectRequest;
import com.apimockhub.exception.ProjectNotFoundException;
import com.apimockhub.model.MockProject;
import com.apimockhub.model.ProjectStatus;
import com.apimockhub.workspace.WorkspaceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Orchestrates project creation, update, deletion and listing.
 */
@Service
public class ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

    private final WorkspaceManager workspaceManager;

    public ProjectService(WorkspaceManager workspaceManager) {
        this.workspaceManager = workspaceManager;
    }

    /**
     * Create a new Mock Project with workspace structure.
     */
    public MockProject createProject(CreateProjectRequest request) {
        validateCreateRequest(request);

        MockProject project = new MockProject();
        project.setProjectId(UUID.randomUUID().toString());
        project.setProjectKey(generateProjectKey(request.getProjectName()));
        project.setProjectName(request.getProjectName().trim());
        project.setDescription(request.getDescription());
        project.setLookupField(request.getLookupField());
        project.setResponseSource(request.getResponseSource());
        project.setApiTitle(request.getApiTitle());
        project.setApiVersion(request.getApiVersion());
        project.setOpenApiVersion(request.getOpenApiVersion());
        project.setTotalEndpoints(request.getTotalEndpoints());
        project.setSelectedEndpoints(request.getSelectedEndpoints());
        project.setOpenApiFilePath(ApplicationConstants.OPENAPI_DIR + "/" + ApplicationConstants.OPENAPI_FILE);
        project.setStatus(ProjectStatus.STOPPED);
        project.setCreatedDate(LocalDateTime.now());
        project.setLastUpdatedDate(LocalDateTime.now());

        workspaceManager.createProjectStructure(project, request.getOpenApiContent());

        log.info("Project created: {} (key: {})", project.getProjectName(), project.getProjectKey());
        return project;
    }

    /**
     * Get all projects as summary list.
     */
    public List<ProjectSummary> getAllProjects() {
        return workspaceManager.loadAllProjects().stream()
                .map(this::toSummary)
                .toList();
    }

    /**
     * Get full project details.
     */
    public MockProject getProject(String projectId) {
        return workspaceManager.loadProjectConfig(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
    }

    /**
     * Update an existing project.
     */
    public MockProject updateProject(String projectId, UpdateProjectRequest request) {
        MockProject project = getProject(projectId);

        if (request.getProjectName() != null && !request.getProjectName().isBlank()) {
            project.setProjectName(request.getProjectName().trim());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getLookupField() != null && !request.getLookupField().isBlank()) {
            project.setLookupField(request.getLookupField());
        }
        if (request.getResponseSource() != null) {
            project.setResponseSource(request.getResponseSource());
        }
        if (request.getSelectedEndpoints() != null && !request.getSelectedEndpoints().isEmpty()) {
            project.setSelectedEndpoints(request.getSelectedEndpoints());
            project.setTotalEndpoints(request.getSelectedEndpoints().size());
        }

        project.setLastUpdatedDate(LocalDateTime.now());
        workspaceManager.saveProjectConfig(project);

        log.info("Project updated: {} ({})", project.getProjectName(), projectId);
        return project;
    }

    /**
     * Delete a project and its workspace.
     */
    public void deleteProject(String projectId) {
        if (!workspaceManager.projectExists(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }

        workspaceManager.deleteProject(projectId);
        log.info("Project deleted: {}", projectId);
    }

    /**
     * Duplicate an existing project with a new ID and key.
     */
    public MockProject duplicateProject(String projectId) {
        MockProject original = getProject(projectId);

        String openApiContent = workspaceManager.readOpenApiContent(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        MockProject duplicate = new MockProject();
        duplicate.setProjectId(UUID.randomUUID().toString());
        duplicate.setProjectKey(generateProjectKey(original.getProjectName() + " Copy"));
        duplicate.setProjectName(original.getProjectName() + " (Copy)");
        duplicate.setDescription(original.getDescription());
        duplicate.setLookupField(original.getLookupField());
        duplicate.setResponseSource(original.getResponseSource());
        duplicate.setApiTitle(original.getApiTitle());
        duplicate.setApiVersion(original.getApiVersion());
        duplicate.setOpenApiVersion(original.getOpenApiVersion());
        duplicate.setTotalEndpoints(original.getTotalEndpoints());
        duplicate.setSelectedEndpoints(original.getSelectedEndpoints());
        duplicate.setOpenApiFilePath(ApplicationConstants.OPENAPI_DIR + "/" + ApplicationConstants.OPENAPI_FILE);
        duplicate.setStatus(ProjectStatus.STOPPED);
        duplicate.setCreatedDate(LocalDateTime.now());
        duplicate.setLastUpdatedDate(LocalDateTime.now());

        workspaceManager.createProjectStructure(duplicate, openApiContent);

        log.info("Project duplicated: {} -> {}", original.getProjectName(), duplicate.getProjectName());
        return duplicate;
    }

    /**
     * Generate a permanent URL-safe project key from the project name.
     * This is created once and never changes even if the project is renamed.
     */
    private String generateProjectKey(String projectName) {
        return projectName.trim().toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    private void validateCreateRequest(CreateProjectRequest request) {
        if (request.getSelectedEndpoints() == null || request.getSelectedEndpoints().isEmpty()) {
            throw new IllegalArgumentException("At least one endpoint must be selected.");
        }
    }

    private ProjectSummary toSummary(MockProject project) {
        return new ProjectSummary(
                project.getProjectId(),
                project.getProjectName(),
                project.getResponseSource(),
                project.getStatus(),
                project.getTotalEndpoints(),
                project.getCreatedDate()
        );
    }
}
