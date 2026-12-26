package com.apimockhub.engine;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Matches incoming request paths against registered endpoint patterns.
 * Supports path parameter extraction from patterns like /customers/{customerId}.
 */
@Component
public class RequestMatcher {

    /**
     * Find the endpoint pattern that matches the incoming request path.
     *
     * @param requestPath the actual request path (e.g., "/customers/1001")
     * @param endpointPatterns registered patterns (e.g., "GET /customers/{customerId}")
     * @param httpMethod the HTTP method of the request
     * @return the matching pattern, or empty if no match found
     */
    public Optional<String> findMatch(String requestPath, List<String> endpointPatterns, String httpMethod) {
        for (String pattern : endpointPatterns) {
            if (matches(requestPath, pattern, httpMethod)) {
                return Optional.of(pattern);
            }
        }
        return Optional.empty();
    }

    /**
     * Check if a request path matches an endpoint pattern.
     */
    private boolean matches(String requestPath, String endpointPattern, String httpMethod) {
        // Pattern format: "GET /customers/{customerId}"
        String[] parts = endpointPattern.split(" ", 2);
        if (parts.length != 2) {
            return false;
        }

        String patternMethod = parts[0];
        String patternPath = parts[1];

        // Check HTTP method
        if (!patternMethod.equalsIgnoreCase(httpMethod)) {
            return false;
        }

        // Compare path segments
        return pathMatches(requestPath, patternPath);
    }

    /**
     * Compare request path segments against pattern path segments.
     * Path parameters (e.g., {customerId}) match any single segment.
     */
    private boolean pathMatches(String requestPath, String patternPath) {
        String[] requestSegments = splitPath(requestPath);
        String[] patternSegments = splitPath(patternPath);

        if (requestSegments.length != patternSegments.length) {
            return false;
        }

        for (int i = 0; i < requestSegments.length; i++) {
            String patternSeg = patternSegments[i];
            String requestSeg = requestSegments[i];

            // Path parameter — matches any value
            if (patternSeg.startsWith("{") && patternSeg.endsWith("}")) {
                continue;
            }

            // Literal segment — must match exactly
            if (!patternSeg.equals(requestSeg)) {
                return false;
            }
        }

        return true;
    }

    private String[] splitPath(String path) {
        String normalized = path.startsWith("/") ? path.substring(1) : path;
        if (normalized.isEmpty()) {
            return new String[0];
        }
        return normalized.split("/");
    }
}
