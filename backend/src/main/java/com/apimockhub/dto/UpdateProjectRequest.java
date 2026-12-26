package com.apimockhub.dto;

import com.apimockhub.model.ResponseSource;

import java.util.List;

/**
 * Request body for updating an existing Mock Project.
 */
public class UpdateProjectRequest {

    private String projectName;
    private String description;
    private String lookupField;
    private ResponseSource responseSource;
    private List<String> selectedEndpoints;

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
}
