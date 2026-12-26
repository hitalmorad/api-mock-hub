package com.apimockhub.dto;

import com.apimockhub.model.ProjectStatus;

/**
 * Response returned after deploy/start/stop operations.
 */
public class DeploymentResponse {

    private String projectId;
    private String projectName;
    private ProjectStatus status;
    private String mockUrl;

    public DeploymentResponse() {
    }

    public DeploymentResponse(String projectId, String projectName, ProjectStatus status, String mockUrl) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.status = status;
        this.mockUrl = mockUrl;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public String getMockUrl() {
        return mockUrl;
    }

    public void setMockUrl(String mockUrl) {
        this.mockUrl = mockUrl;
    }
}
