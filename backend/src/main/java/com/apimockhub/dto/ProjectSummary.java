package com.apimockhub.dto;

import com.apimockhub.model.ProjectStatus;
import com.apimockhub.model.ResponseSource;

import java.time.LocalDateTime;

/**
 * Lightweight project information for the project list view.
 */
public class ProjectSummary {

    private String projectId;
    private String projectName;
    private ResponseSource responseSource;
    private ProjectStatus status;
    private int totalEndpoints;
    private LocalDateTime createdDate;

    public ProjectSummary() {
    }

    public ProjectSummary(String projectId, String projectName, ResponseSource responseSource,
                          ProjectStatus status, int totalEndpoints, LocalDateTime createdDate) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.responseSource = responseSource;
        this.status = status;
        this.totalEndpoints = totalEndpoints;
        this.createdDate = createdDate;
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

    public ResponseSource getResponseSource() {
        return responseSource;
    }

    public void setResponseSource(ResponseSource responseSource) {
        this.responseSource = responseSource;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public int getTotalEndpoints() {
        return totalEndpoints;
    }

    public void setTotalEndpoints(int totalEndpoints) {
        this.totalEndpoints = totalEndpoints;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
}
