package com.apimockhub.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * Extracts the lookup field value from an incoming request.
 * Checks path parameters first, then query parameters, then request body.
 */
@Component
public class LookupResolver {

    private static final Logger log = LoggerFactory.getLogger(LookupResolver.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Resolve the lookup value from the request using multiple sources.
     * Priority: path parameter > query parameter > request body.
     */
    public Optional<String> resolve(String requestPath, String endpointPattern, String lookupField,
                                     Map<String, String> queryParams, String requestBody) {

        // 1. Try path parameter
        Optional<String> fromPath = resolveFromPath(requestPath, endpointPattern, lookupField);
        if (fromPath.isPresent()) {
            return fromPath;
        }

        // 2. Try query parameter
        Optional<String> fromQuery = resolveFromQueryParams(queryParams, lookupField);
        if (fromQuery.isPresent()) {
            return fromQuery;
        }

        // 3. Try request body (JSON)
        return resolveFromRequestBody(requestBody, lookupField);
    }

    /**
     * Extract lookup value from path parameters.
     */
    private Optional<String> resolveFromPath(String requestPath, String endpointPattern, String lookupField) {
        String patternPath = endpointPattern.contains(" ")
                ? endpointPattern.split(" ", 2)[1]
                : endpointPattern;

        String[] requestSegments = splitPath(requestPath);
        String[] patternSegments = splitPath(patternPath);

        if (requestSegments.length != patternSegments.length) {
            return Optional.empty();
        }

        for (int i = 0; i < patternSegments.length; i++) {
            String seg = patternSegments[i];
            if (seg.startsWith("{") && seg.endsWith("}")) {
                String paramName = seg.substring(1, seg.length() - 1);
                if (paramName.equals(lookupField)) {
                    return Optional.of(requestSegments[i]);
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Extract lookup value from query parameters.
     */
    private Optional<String> resolveFromQueryParams(Map<String, String> queryParams, String lookupField) {
        if (queryParams == null || queryParams.isEmpty()) {
            return Optional.empty();
        }

        String value = queryParams.get(lookupField);
        if (value != null && !value.isBlank()) {
            return Optional.of(value);
        }

        return Optional.empty();
    }

    /**
     * Extract lookup value from JSON request body.
     */
    private Optional<String> resolveFromRequestBody(String requestBody, String lookupField) {
        if (requestBody == null || requestBody.isBlank()) {
            return Optional.empty();
        }

        try {
            JsonNode root = objectMapper.readTree(requestBody);
            JsonNode fieldNode = root.get(lookupField);

            if (fieldNode != null && !fieldNode.isNull()) {
                String value = fieldNode.asText();
                if (value != null && !value.isBlank()) {
                    return Optional.of(value);
                }
            }
        } catch (Exception e) {
            log.debug("Could not parse request body as JSON: {}", e.getMessage());
        }

        return Optional.empty();
    }

    private String[] splitPath(String path) {
        String normalized = path.startsWith("/") ? path.substring(1) : path;
        if (normalized.isEmpty()) {
            return new String[0];
        }
        return normalized.split("/");
    }
}
