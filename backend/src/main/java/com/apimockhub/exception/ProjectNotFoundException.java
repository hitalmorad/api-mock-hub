package com.apimockhub.exception;

/**
 * Thrown when a requested project does not exist.
 */
public class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException(String projectId) {
        super("Project not found: " + projectId);
    }
}
