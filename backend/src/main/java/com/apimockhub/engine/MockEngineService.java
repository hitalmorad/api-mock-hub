package com.apimockhub.engine;

import com.apimockhub.model.MockProject;
import com.apimockhub.model.ProjectStatus;
import com.apimockhub.workspace.WorkspaceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * Orchestrates the mock API runtime.
 * Delegates to RequestMatcher, LookupResolver, and ResponseLoader.
 */
@Service
public class MockEngineService {

    private static final Logger log = LoggerFactory.getLogger(MockEngineService.class);

    private final MockRegistry registry;
    private final RequestMatcher requestMatcher;
    private final LookupResolver lookupResolver;
    private final ResponseLoader responseLoader;
    private final WorkspaceManager workspaceManager;

    public MockEngineService(MockRegistry registry, RequestMatcher requestMatcher,
                             LookupResolver lookupResolver, ResponseLoader responseLoader,
                             WorkspaceManager workspaceManager) {
        this.registry = registry;
        this.requestMatcher = requestMatcher;
        this.lookupResolver = lookupResolver;
        this.responseLoader = responseLoader;
        this.workspaceManager = workspaceManager;
    }

    /**
     * Handle an incoming mock request.
     * Project config is already in memory. Only response data is read from disk.
     */
    public Optional<String> handleRequest(String projectKey, String endpointPath, String httpMethod,
                                           Map<String, String> queryParams, String requestBody) {

        // 1. Find the running project (already in memory)
        Optional<MockProject> projectOpt = registry.findByKey(projectKey);
        if (projectOpt.isEmpty()) {
            log.debug("No running project found for key: {}", projectKey);
            return Optional.empty();
        }

        MockProject project = projectOpt.get();

        // 2. Match the request to a registered endpoint
        Optional<String> matchedEndpoint = requestMatcher.findMatch(
                endpointPath, project.getSelectedEndpoints(), httpMethod);

        if (matchedEndpoint.isEmpty()) {
            log.debug("No endpoint match for {} {} in project {}", httpMethod, endpointPath, project.getProjectName());
            return Optional.empty();
        }

        // 3. Extract the lookup value from path, query params, or body
        Optional<String> lookupValue = lookupResolver.resolve(
                endpointPath, matchedEndpoint.get(), project.getLookupField(),
                queryParams, requestBody);

        if (lookupValue.isEmpty()) {
            if ("GET".equalsIgnoreCase(httpMethod) || "POST".equalsIgnoreCase(httpMethod)) {
                log.debug("No lookup value for {} {} in project {}; returning all responses",
                        httpMethod, endpointPath, project.getProjectName());
                return responseLoader.loadAllResponses(project);
            }
            log.debug("Could not resolve lookup field '{}' from request", project.getLookupField());
            return Optional.empty();
        }

        // 4. Load response data from disk
        Optional<String> response = responseLoader.loadResponse(project, lookupValue.get());

        if (response.isEmpty()) {
            log.debug("No response data found for lookup value '{}' in project {}",
                    lookupValue.get(), project.getProjectName());
        }

        return response;
    }

    /**
     * Start a project - load config into memory and register for serving.
     */
    public void startProject(MockProject project) {
        project.setStatus(ProjectStatus.RUNNING);
        workspaceManager.saveProjectConfig(project);
        registry.register(project);
        log.info("Project started: {} -> /mock/{}", project.getProjectName(), project.getProjectKey());
    }

    /**
     * Stop a project - remove from in-memory registry.
     */
    public void stopProject(MockProject project) {
        project.setStatus(ProjectStatus.STOPPED);
        workspaceManager.saveProjectConfig(project);
        registry.unregister(project);
        log.info("Project stopped: {}", project.getProjectName());
    }

    /**
     * Check if a project is currently running.
     */
    public boolean isRunning(String projectId) {
        return registry.isRunning(projectId);
    }
}
