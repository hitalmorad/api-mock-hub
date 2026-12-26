package com.apimockhub.controller;

import com.apimockhub.dto.ApiResponse;
import com.apimockhub.dto.CreateProjectRequest;
import com.apimockhub.dto.ProjectSummary;
import com.apimockhub.dto.UpdateProjectRequest;
import com.apimockhub.model.MockProject;
import com.apimockhub.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for project management operations.
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * Create a new Mock Project.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<MockProject>> createProject(
            @Valid @RequestBody CreateProjectRequest request) {

        MockProject project = projectService.createProject(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Project created successfully.", project));
    }

    /**
     * Get all projects.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectSummary>>> getAllProjects() {
        List<ProjectSummary> projects = projectService.getAllProjects();
        return ResponseEntity.ok(ApiResponse.success("Projects retrieved successfully.", projects));
    }

    /**
     * Get a single project by ID.
     */
    @GetMapping("/{projectId}")
    public ResponseEntity<ApiResponse<MockProject>> getProject(@PathVariable String projectId) {
        MockProject project = projectService.getProject(projectId);
        return ResponseEntity.ok(ApiResponse.success("Project retrieved successfully.", project));
    }

    /**
     * Update an existing project.
     */
    @PutMapping("/{projectId}")
    public ResponseEntity<ApiResponse<MockProject>> updateProject(
            @PathVariable String projectId,
            @RequestBody UpdateProjectRequest request) {

        MockProject project = projectService.updateProject(projectId, request);
        return ResponseEntity.ok(ApiResponse.success("Project updated successfully.", project));
    }

    /**
     * Delete a project.
     */
    @DeleteMapping("/{projectId}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable String projectId) {
        projectService.deleteProject(projectId);
        return ResponseEntity.ok(ApiResponse.success("Project deleted successfully.", null));
    }

    /**
     * Duplicate an existing project.
     */
    @PostMapping("/{projectId}/duplicate")
    public ResponseEntity<ApiResponse<MockProject>> duplicateProject(@PathVariable String projectId) {
        MockProject project = projectService.duplicateProject(projectId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Project duplicated successfully.", project));
    }
}
