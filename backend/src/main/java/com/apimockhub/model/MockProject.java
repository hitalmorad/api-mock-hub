package com.apimockhub.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a Mock API project with its configuration.
 */
public class MockProject {

    private String projectId;
    private String projectKey;
    private String projectName;
    private String description;
    private String lookupField;
    private ResponseSource responseSource;
    private String openApiFilePath;
    private String apiTitle;
    private String apiVersion;
    private String openApiVersion;
    private int totalEndpoints;
    private List<String> selectedEndpoints;
    private ProjectStatus status;
    private LocalDateTime createdDate;
    private LocalDateTime lastUpdatedDate;

    public MockProject() {
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getProjectKey() {
        return projectKey;
    }

    public void setProjectKey(String projectKey) {
        this.projectKey = projectKey;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLookupField() {
        return lookupField;
    }

    public void setLookupField(String lookupField) {
        this.lookupField = lookupField;
    }

    public ResponseSource getResponseSource() {
        return responseSource;
    }

    public void setResponseSource(ResponseSource responseSource) {
        this.responseSource = responseSource;
    }

    public String getOpenApiFilePath() {
        return openApiFilePath;
    }

    public void setOpenApiFilePath(String openApiFilePath) {
        this.openApiFilePath = openApiFilePath;
    }

    public String getApiTitle() {
        return apiTitle;
    }

    public void setApiTitle(String apiTitle) {
        this.apiTitle = apiTitle;
    }

    public String getApiVersion() {
        return apiVersion;
    }

    public void setApiVersion(String apiVersion) {
        this.apiVersion = apiVersion;
    }

    public String getOpenApiVersion() {
        return openApiVersion;
    }

    public void setOpenApiVersion(String openApiVersion) {
        this.openApiVersion = openApiVersion;
    }

    public int getTotalEndpoints() {
        return totalEndpoints;
    }

    public void setTotalEndpoints(int totalEndpoints) {
        this.totalEndpoints = totalEndpoints;
    }

    public List<String> getSelectedEndpoints() {
        return selectedEndpoints;
    }

    public void setSelectedEndpoints(List<String> selectedEndpoints) {
        this.selectedEndpoints = selectedEndpoints;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getLastUpdatedDate() {
        return lastUpdatedDate;
    }

    public void setLastUpdatedDate(LocalDateTime lastUpdatedDate) {
        this.lastUpdatedDate = lastUpdatedDate;
    }
}
