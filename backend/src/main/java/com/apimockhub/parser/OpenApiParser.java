package com.apimockhub.parser;

import com.apimockhub.dto.EndpointInfo;
import com.apimockhub.dto.OpenApiImportResult;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses OpenAPI 3.x specifications and extracts endpoint information.
 * Supports OpenAPI 3.0 and 3.1. Swagger/OpenAPI 2.0 is rejected in V1.
 */
@Component
public class OpenApiParser {

    private static final Logger log = LoggerFactory.getLogger(OpenApiParser.class);

    /**
     * Parse an OpenAPI specification from its string content.
     *
     * @param content the raw YAML or JSON content of the specification
     * @return parsed import result containing all discovered endpoints and metadata
     * @throws OpenApiParseException if the specification cannot be parsed or is unsupported
     */
    public OpenApiImportResult parse(String content) {
        rejectSwagger2(content);

        ParseOptions options = new ParseOptions();
        options.setResolve(true);
        options.setResolveFully(true);

        SwaggerParseResult parseResult = new OpenAPIV3Parser().readContents(content, null, options);

        if (parseResult.getOpenAPI() == null) {
            String errors = parseResult.getMessages() != null
                    ? String.join("; ", parseResult.getMessages())
                    : "Unknown parsing error";
            throw new OpenApiParseException("Failed to parse OpenAPI specification: " + errors);
        }

        OpenAPI openAPI = parseResult.getOpenAPI();
        log.info("Successfully parsed OpenAPI specification: {}", getApiTitle(openAPI));

        return buildImportResult(openAPI);
    }

    /**
     * Reject Swagger/OpenAPI 2.0 files with a clear error message.
     */
    private void rejectSwagger2(String content) {
        String trimmed = content.trim();
        if (trimmed.contains("\"swagger\"") || trimmed.contains("swagger:") || trimmed.contains("'swagger'")) {
            throw new OpenApiParseException(
                    "Only OpenAPI 3.x specifications are supported in V1. "
                    + "The uploaded file appears to be a Swagger/OpenAPI 2.0 specification.");
        }
    }

    private OpenApiImportResult buildImportResult(OpenAPI openAPI) {
        OpenApiImportResult result = new OpenApiImportResult();

        result.setApiTitle(getApiTitle(openAPI));
        result.setApiVersion(getApiVersion(openAPI));
        result.setOpenApiVersion(getOpenApiVersion(openAPI));

        List<EndpointInfo> endpoints = discoverEndpoints(openAPI);
        result.setEndpoints(endpoints);
        result.setTotalEndpoints(endpoints.size());
        result.setMethodCounts(countMethods(endpoints));

        List<String> lookupFields = extractLookupFields(endpoints);
        result.setAvailableLookupFields(lookupFields);
        result.setSuggestedLookupField(suggestLookupField(lookupFields));
        result.setSuggestedResponseSource("Excel");

        return result;
    }

    private String getApiTitle(OpenAPI openAPI) {
        if (openAPI.getInfo() != null && openAPI.getInfo().getTitle() != null) {
            return openAPI.getInfo().getTitle();
        }
        return "Untitled API";
    }

    private String getApiVersion(OpenAPI openAPI) {
        if (openAPI.getInfo() != null && openAPI.getInfo().getVersion() != null) {
            return openAPI.getInfo().getVersion();
        }
        return "Unknown";
    }

    private String getOpenApiVersion(OpenAPI openAPI) {
        if (openAPI.getOpenapi() != null) {
            return openAPI.getOpenapi();
        }
        return "3.0.0";
    }

    private List<EndpointInfo> discoverEndpoints(OpenAPI openAPI) {
        List<EndpointInfo> endpoints = new ArrayList<>();

        if (openAPI.getPaths() == null) {
            return endpoints;
        }

        for (Map.Entry<String, PathItem> pathEntry : openAPI.getPaths().entrySet()) {
            String path = pathEntry.getKey();
            PathItem pathItem = pathEntry.getValue();

            addEndpointIfPresent(endpoints, path, "GET", pathItem.getGet(), pathItem);
            addEndpointIfPresent(endpoints, path, "POST", pathItem.getPost(), pathItem);
            addEndpointIfPresent(endpoints, path, "PUT", pathItem.getPut(), pathItem);
            addEndpointIfPresent(endpoints, path, "DELETE", pathItem.getDelete(), pathItem);
            addEndpointIfPresent(endpoints, path, "PATCH", pathItem.getPatch(), pathItem);
        }

        return endpoints;
    }

    private void addEndpointIfPresent(List<EndpointInfo> endpoints, String path,
                                       String method, Operation operation, PathItem pathItem) {
        if (operation == null) {
            return;
        }

        List<String> pathParams = new ArrayList<>();
        List<String> queryParams = new ArrayList<>();

        // Collect path-level parameters
        if (pathItem.getParameters() != null) {
            categorizeParameters(pathItem.getParameters(), pathParams, queryParams);
        }

        // Collect operation-level parameters
        if (operation.getParameters() != null) {
            categorizeParameters(operation.getParameters(), pathParams, queryParams);
        }

        String operationId = operation.getOperationId();
        String summary = operation.getSummary();

        EndpointInfo endpoint = new EndpointInfo(path, method, operationId, summary, pathParams, queryParams);
        endpoints.add(endpoint);
    }

    private void categorizeParameters(List<Parameter> parameters,
                                       List<String> pathParams, List<String> queryParams) {
        for (Parameter param : parameters) {
            if (param == null || param.getName() == null) {
                continue;
            }

            String in = param.getIn();
            if ("path".equals(in) && !pathParams.contains(param.getName())) {
                pathParams.add(param.getName());
            } else if ("query".equals(in) && !queryParams.contains(param.getName())) {
                queryParams.add(param.getName());
            }
        }
    }

    private Map<String, Integer> countMethods(List<EndpointInfo> endpoints) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("GET", 0);
        counts.put("POST", 0);
        counts.put("PUT", 0);
        counts.put("DELETE", 0);
        counts.put("PATCH", 0);

        for (EndpointInfo endpoint : endpoints) {
            counts.merge(endpoint.getMethod(), 1, Integer::sum);
        }

        counts.entrySet().removeIf(entry -> entry.getValue() == 0);
        return counts;
    }

    private List<String> extractLookupFields(List<EndpointInfo> endpoints) {
        List<String> lookupFields = new ArrayList<>();

        for (EndpointInfo endpoint : endpoints) {
            if (endpoint.getPathParameters() != null) {
                for (String param : endpoint.getPathParameters()) {
                    if (!lookupFields.contains(param)) {
                        lookupFields.add(param);
                    }
                }
            }
        }

        return lookupFields;
    }

    private String suggestLookupField(List<String> lookupFields) {
        if (lookupFields.isEmpty()) {
            return null;
        }
        return lookupFields.get(0);
    }
}
