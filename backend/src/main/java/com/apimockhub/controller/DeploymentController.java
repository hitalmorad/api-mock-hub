package com.apimockhub.controller;

import com.apimockhub.dto.ApiResponse;
import com.apimockhub.dto.DeploymentResponse;
import com.apimockhub.engine.MockEngineService;
import com.apimockhub.model.MockProject;
import com.apimockhub.model.ProjectStatus;
import com.apimockhub.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for project deployment operations (deploy, start, stop).
 */
@RestController
@RequestMapping("/api/projects/{projectId}")
public class DeploymentController {

    private final ProjectService projectService;
    private final MockEngineService mockEngineService;

    public DeploymentController(ProjectService projectService, MockEngineService mockEngineService) {
        this.projectService = projectService;
        this.mockEngineService = mockEngineService;
    }

    /**
     * Deploy a project (same as start for V1).
     */
    @PostMapping("/deploy")
    public ResponseEntity<ApiResponse<DeploymentResponse>> deployProject(@PathVariable String projectId) {
        return startProject(projectId);
    }

    /**
     * Start a project - register mock APIs.
     */
    @PostMapping("/start")
    public ResponseEntity<ApiResponse<DeploymentResponse>> startProject(@PathVariable String projectId) {
        MockProject project = projectService.getProject(projectId);
        mockEngineService.startProject(project);

        String mockUrl = "/mock/" + project.getProjectKey();

        DeploymentResponse response = new DeploymentResponse(
                project.getProjectId(),
                project.getProjectName(),
                ProjectStatus.RUNNING,
                mockUrl
        );

        return ResponseEntity.ok(
                ApiResponse.success("Mock API started successfully.", response));
    }

    /**
     * Stop a project - unregister mock APIs.
     */
    @PostMapping("/stop")
    public ResponseEntity<ApiResponse<DeploymentResponse>> stopProject(@PathVariable String projectId) {
        MockProject project = projectService.getProject(projectId);
        mockEngineService.stopProject(project);

        DeploymentResponse response = new DeploymentResponse(
                project.getProjectId(),
                project.getProjectName(),
                ProjectStatus.STOPPED,
                null
        );

        return ResponseEntity.ok(
                ApiResponse.success("Mock API stopped successfully.", response));
    }
}
