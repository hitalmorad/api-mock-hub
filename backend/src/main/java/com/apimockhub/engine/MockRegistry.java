package com.apimockhub.engine;

import com.apimockhub.model.MockProject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory registry of deployed (running) mock projects.
 * Projects are registered on start and removed on stop.
 * Uses the permanent projectKey for URL routing.
 */
@Component
public class MockRegistry {

    private static final Logger log = LoggerFactory.getLogger(MockRegistry.class);

    private final Map<String, MockProject> runningProjects = new ConcurrentHashMap<>();

    /**
     * Register a project as running using its permanent projectKey.
     */
    public void register(MockProject project) {
        String key = project.getProjectKey();
        runningProjects.put(key, project);
        log.info("Mock registered: /mock/{}", key);
    }

    /**
     * Unregister a project (stop serving).
     */
    public void unregister(MockProject project) {
        String key = project.getProjectKey();
        runningProjects.remove(key);
        log.info("Mock unregistered: /mock/{}", key);
    }

    /**
     * Find a running project by its URL key.
     */
    public Optional<MockProject> findByKey(String projectKey) {
        return Optional.ofNullable(runningProjects.get(projectKey));
    }

    /**
     * Check if a project is currently running.
     */
    public boolean isRunning(String projectId) {
        return runningProjects.values().stream()
                .anyMatch(p -> p.getProjectId().equals(projectId));
    }

    /**
     * Get count of running projects.
     */
    public int getRunningCount() {
        return runningProjects.size();
    }
}
