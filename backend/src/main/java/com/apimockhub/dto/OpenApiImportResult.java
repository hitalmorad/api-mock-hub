package com.apimockhub.dto;

import java.util.List;
import java.util.Map;

/**
 * Contains the complete parsed result of an uploaded OpenAPI specification.
 */
public class OpenApiImportResult {

    private String apiTitle;
    private String apiVersion;
    private String openApiVersion;
    private int totalEndpoints;
    private Map<String, Integer> methodCounts;
    private List<EndpointInfo> endpoints;
    private List<String> availableLookupFields;
    private String suggestedLookupField;
    private String suggestedResponseSource;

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

    public Map<String, Integer> getMethodCounts() {
        return methodCounts;
    }

    public void setMethodCounts(Map<String, Integer> methodCounts) {
        this.methodCounts = methodCounts;
    }

    public List<EndpointInfo> getEndpoints() {
        return endpoints;
    }

    public void setEndpoints(List<EndpointInfo> endpoints) {
        this.endpoints = endpoints;
    }

    public List<String> getAvailableLookupFields() {
        return availableLookupFields;
    }

    public void setAvailableLookupFields(List<String> availableLookupFields) {
        this.availableLookupFields = availableLookupFields;
    }

    public String getSuggestedLookupField() {
        return suggestedLookupField;
    }

    public void setSuggestedLookupField(String suggestedLookupField) {
        this.suggestedLookupField = suggestedLookupField;
    }

    public String getSuggestedResponseSource() {
        return suggestedResponseSource;
    }

    public void setSuggestedResponseSource(String suggestedResponseSource) {
        this.suggestedResponseSource = suggestedResponseSource;
    }
}
