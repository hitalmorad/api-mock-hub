package com.apimockhub.controller;

import com.apimockhub.dto.ApiResponse;
import com.apimockhub.dto.GenerationSummary;
import com.apimockhub.service.TestDataService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for generating test data into a project's workspace.
 */
@RestController
@RequestMapping("/api/projects/{projectId}")
public class TestDataController {

    private final TestDataService testDataService;

    public TestDataController(TestDataService testDataService) {
        this.testDataService = testDataService;
    }

    /**
     * Generate sample test data directly into the project's responses folder.
     */
    @PostMapping("/generate-test-data")
    public ResponseEntity<ApiResponse<GenerationSummary>> generateTestData(
            @PathVariable String projectId,
            @RequestParam(defaultValue = "10") @Min(1) @Max(1000) int numberOfRecords) {

        GenerationSummary summary = testDataService.generateForProject(projectId, numberOfRecords);

        return ResponseEntity.ok(
                ApiResponse.success("Test data generated successfully.", summary));
    }
}
