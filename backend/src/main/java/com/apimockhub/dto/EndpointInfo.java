package com.apimockhub.dto;

import java.util.List;

/**
 * Represents a single API endpoint discovered from the OpenAPI specification.
 */
public class EndpointInfo {

    private String path;
    private String method;
    private String operationId;
    private String summary;
    private List<String> pathParameters;
    private List<String> queryParameters;

    public EndpointInfo() {
    }

    public EndpointInfo(String path, String method, String operationId, String summary,
                        List<String> pathParameters, List<String> queryParameters) {
        this.path = path;
        this.method = method;
        this.operationId = operationId;
        this.summary = summary;
        this.pathParameters = pathParameters;
        this.queryParameters = queryParameters;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getOperationId() {
        return operationId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getPathParameters() {
        return pathParameters;
    }

    public void setPathParameters(List<String> pathParameters) {
        this.pathParameters = pathParameters;
    }

    public List<String> getQueryParameters() {
        return queryParameters;
    }

    public void setQueryParameters(List<String> queryParameters) {
        this.queryParameters = queryParameters;
    }
}
