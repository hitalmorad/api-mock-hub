package com.apimockhub.dto;

import com.apimockhub.model.ResponseSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Request body for creating a new Mock Project.
 */
public class CreateProjectRequest {

    @NotBlank(message = "Project name is required.")
    private String projectName;

    private String description;

    @NotBlank(message = "Lookup field is required.")
    private String lookupField;

    @NotNull(message = "Response source is required.")
    private ResponseSource responseSource;

    @NotNull(message = "At least one endpoint must be selected.")
    private List<String> selectedEndpoints;

    @NotBlank(message = "OpenAPI content is required.")
    private String openApiContent;

    private String apiTitle;
    private String apiVersion;
    private String openApiVersion;
    private int totalEndpoints;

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

    public List<String> getSelectedEndpoints() {
        return selectedEndpoints;
    }

    public void setSelectedEndpoints(List<String> selectedEndpoints) {
        this.selectedEndpoints = selectedEndpoints;
    }

    public String getOpenApiContent() {
        return openApiContent;
    }

    public void setOpenApiContent(String openApiContent) {
        this.openApiContent = openApiContent;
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
}
