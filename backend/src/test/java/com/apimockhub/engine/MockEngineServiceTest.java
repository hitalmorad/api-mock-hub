package com.apimockhub.engine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.apimockhub.constant.ApplicationConstants;
import com.apimockhub.model.MockProject;
import com.apimockhub.model.ResponseSource;
import com.apimockhub.storage.CsvWriter;
import com.apimockhub.storage.ExcelWriter;
import com.apimockhub.workspace.WorkspaceManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MockEngineServiceTest {

    @TempDir
    Path tempDir;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private WorkspaceManager workspaceManager;
    private MockEngineService engine;

    @BeforeEach
    void setUp() {
        workspaceManager = new WorkspaceManager(tempDir.toString());
        MockRegistry registry = new MockRegistry();
        RequestMatcher matcher = new RequestMatcher();
        LookupResolver lookupResolver = new LookupResolver();
        ResponseLoader responseLoader = new ResponseLoader(workspaceManager);
        engine = new MockEngineService(registry, matcher, lookupResolver, responseLoader, workspaceManager);
    }

    private MockProject createAndStartProject(String id, String key, ResponseSource source) {
        MockProject project = new MockProject();
        project.setProjectId(id);
        project.setProjectName("Customer API");
        project.setProjectKey(key);
        project.setResponseSource(source);
        project.setLookupField("customerId");
        project.setSelectedEndpoints(List.of(
                "GET /customers",
                "POST /customers",
                "POST /customers/search",
                "GET /customers/{customerId}",
                "PUT /customers/{customerId}",
                "DELETE /customers/{customerId}"
        ));
        workspaceManager.createProjectStructure(project, "openapi: 3.0.3\ninfo:\n  title: Customer API\n  version: 1.0.0\npaths: {}");
        engine.startProject(project);
        return project;
    }

    private Path responsesDir(MockProject project) {
        return workspaceManager.getProjectDir(project.getProjectId()).resolve(ApplicationConstants.RESPONSES_DIR);
    }

    @Test
    void excelGetAndPostWorkWithAndWithoutLookup() throws Exception {
        MockProject project = createAndStartProject("p-excel", "customer-excel", ResponseSource.EXCEL);
        String[] headers = {"customerId", "name", "status"};
        List<Map<String, String>> records = List.of(
                Map.of("customerId", "1001", "name", "Aarav", "status", "Active"),
                Map.of("customerId", "1002", "name", "Jane", "status", "Approved")
        );
        new ExcelWriter().write(responsesDir(project).resolve("customers.xlsx"), headers, records);

        // Bare GET -> returns all rows as JSON array
        Optional<String> allGet = engine.handleRequest("customer-excel", "/customers", "GET", Map.of(), null);
        assertTrue(allGet.isPresent());
        JsonNode allGetNode = objectMapper.readTree(allGet.get());
        assertTrue(allGetNode.isArray());
        assertEquals(2, allGetNode.size());
        assertEquals("1001", allGetNode.get(0).get("customerId").asText());

        // Bare POST (empty body) -> returns all rows
        Optional<String> allPostEmpty = engine.handleRequest("customer-excel", "/customers", "POST", Map.of(), null);
        assertTrue(allPostEmpty.isPresent());
        assertEquals(2, objectMapper.readTree(allPostEmpty.get()).size());

        // POST with {} -> returns all rows
        Optional<String> allPostObj = engine.handleRequest("customer-excel", "/customers", "POST", Map.of(), "{}");
        assertTrue(allPostObj.isPresent());
        assertEquals(2, objectMapper.readTree(allPostObj.get()).size());

        // POST with blank lookup value -> returns all rows
        Optional<String> allPostBlank = engine.handleRequest("customer-excel", "/customers/search", "POST", Map.of(), "{\"customerId\":\"   \"}");
        assertTrue(allPostBlank.isPresent());
        assertEquals(2, objectMapper.readTree(allPostBlank.get()).size());

        // GET path param -> single object
        Optional<String> byPath = engine.handleRequest("customer-excel", "/customers/1001", "GET", Map.of(), null);
        assertTrue(byPath.isPresent());
        assertEquals("Aarav", objectMapper.readTree(byPath.get()).get("name").asText());

        // GET query param -> single object
        Optional<String> byQuery = engine.handleRequest("customer-excel", "/customers", "GET", Map.of("customerId", "1002"), null);
        assertTrue(byQuery.isPresent());
        assertEquals("Jane", objectMapper.readTree(byQuery.get()).get("name").asText());

        // POST body lookup -> single object
        Optional<String> byBody = engine.handleRequest("customer-excel", "/customers", "POST", Map.of(), "{\"customerId\":\"1002\"}");
        assertTrue(byBody.isPresent());
        assertEquals("Jane", objectMapper.readTree(byBody.get()).get("name").asText());

        // POST unknown lookup -> empty (404)
        Optional<String> missing = engine.handleRequest("customer-excel", "/customers", "POST", Map.of(), "{\"customerId\":\"9999\"}");
        assertTrue(missing.isEmpty());
    }

    @Test
    void csvGetAndPostWithoutLookupReturnAllRows() throws Exception {
        MockProject project = createAndStartProject("p-csv", "customer-csv", ResponseSource.CSV);
        String[] headers = {"customerId", "name"};
        List<Map<String, String>> records = List.of(
                Map.of("customerId", "1001", "name", "Aarav"),
                Map.of("customerId", "1002", "name", "Jane")
        );
        new CsvWriter().write(responsesDir(project).resolve("customers.csv"), headers, records);

        JsonNode getNodes = objectMapper.readTree(
                engine.handleRequest("customer-csv", "/customers", "GET", Map.of(), null).orElseThrow());
        JsonNode postNodes = objectMapper.readTree(
                engine.handleRequest("customer-csv", "/customers", "POST", Map.of(), "{}").orElseThrow());

        assertEquals(2, getNodes.size());
        assertEquals(2, postNodes.size());
    }

    @Test
    void jsonRepositoryGetAndPostWithoutLookupReturnAllFilesSorted() throws Exception {
        MockProject project = createAndStartProject("p-json", "customer-json", ResponseSource.JSON);
        Files.writeString(responsesDir(project).resolve("1002.json"), "{\"customerId\":\"1002\",\"name\":\"Jane\"}");
        Files.writeString(responsesDir(project).resolve("1001.json"), "{\"customerId\":\"1001\",\"name\":\"Aarav\"}");

        JsonNode getNodes = objectMapper.readTree(
                engine.handleRequest("customer-json", "/customers", "GET", Map.of(), null).orElseThrow());
        assertTrue(getNodes.isArray());
        assertEquals(2, getNodes.size());
        assertEquals("1001", getNodes.get(0).get("customerId").asText());
        assertEquals("1002", getNodes.get(1).get("customerId").asText());

        JsonNode postNodes = objectMapper.readTree(
                engine.handleRequest("customer-json", "/customers/search", "POST", Map.of(), "{}").orElseThrow());
        assertEquals(2, postNodes.size());
    }
}
