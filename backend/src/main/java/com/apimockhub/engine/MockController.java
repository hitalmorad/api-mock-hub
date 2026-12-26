package com.apimockhub.engine;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Catch-all controller for serving generated Mock API responses.
 * Handles GET, POST, PUT, and DELETE requests under /mock/**.
 */
@RestController
public class MockController {

    private static final Logger log = LoggerFactory.getLogger(MockController.class);

    private final MockEngineService mockEngineService;

    public MockController(MockEngineService mockEngineService) {
        this.mockEngineService = mockEngineService;
    }

    /**
     * Handle all mock API requests.
     * URL format: /mock/{projectKey}/{endpointPath}
     * Example: GET /mock/customer-api/customers/1001
     */
    @RequestMapping("/mock/**")
    public ResponseEntity<String> handleMockRequest(HttpServletRequest request) {
        String fullPath = request.getRequestURI();
        String httpMethod = request.getMethod();

        // Parse the URL: /mock/{projectKey}/{rest...}
        String afterMock = fullPath.substring("/mock/".length());
        int firstSlash = afterMock.indexOf('/');

        if (firstSlash < 0) {
            return notFound("Invalid mock URL. Expected format: /mock/{project}/{endpoint}");
        }

        String projectKey = afterMock.substring(0, firstSlash);
        String endpointPath = afterMock.substring(firstSlash);

        // Collect query parameters
        Map<String, String> queryParams = extractQueryParams(request);

        // Read request body for POST/PUT/PATCH
        String requestBody = readRequestBody(request);

        // Delegate to the engine
        Optional<String> response = mockEngineService.handleRequest(
                projectKey, endpointPath, httpMethod, queryParams, requestBody);

        if (response.isEmpty()) {
            return notFound("No mock response found.");
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.get());
    }

    private Map<String, String> extractQueryParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> parameterMap = request.getParameterMap();

        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            String[] values = entry.getValue();
            if (values != null && values.length > 0) {
                params.put(entry.getKey(), values[0]);
            }
        }

        return params;
    }

    private String readRequestBody(HttpServletRequest request) {
        String method = request.getMethod();
        if (!"POST".equalsIgnoreCase(method) && !"PUT".equalsIgnoreCase(method)) {
            return null;
        }

        try {
            byte[] bytes = request.getInputStream().readAllBytes();
            if (bytes.length == 0) {
                return null;
            }
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.debug("Could not read request body: {}", e.getMessage());
            return null;
        }
    }

    private ResponseEntity<String> notFound(String message) {
        String body = "{\"message\":\"" + message + "\"}";
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
