package com.apimockhub.controller;

import com.apimockhub.dto.ApiResponse;
import com.apimockhub.model.MockProject;
import com.apimockhub.service.ProjectService;
import com.apimockhub.service.ResponseDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST controller for response data file management.
 */
@RestController
@RequestMapping("/api/projects/{projectId}")
public class ResponseDataController {

    private final ResponseDataService responseDataService;
    private final ProjectService projectService;

    public ResponseDataController(ResponseDataService responseDataService, ProjectService projectService) {
        this.responseDataService = responseDataService;
        this.projectService = projectService;
    }

    /**
     * Upload response data files to a project.
     */
    @PostMapping("/response-data")
    public ResponseEntity<ApiResponse<List<String>>> uploadResponseData(
            @PathVariable String projectId,
            @RequestParam("files") MultipartFile[] files) {

        MockProject project = projectService.getProject(projectId);
        List<String> uploaded = responseDataService.uploadResponseData(
                projectId, files, project.getResponseSource());

        return ResponseEntity.ok(
                ApiResponse.success("Response data uploaded successfully.", uploaded));
    }

    /**
     * List all response data files for a project.
     */
    @GetMapping("/response-data")
    public ResponseEntity<ApiResponse<List<String>>> listResponseFiles(
            @PathVariable String projectId) {

        List<String> files = responseDataService.listResponseFiles(projectId);
        return ResponseEntity.ok(
                ApiResponse.success("Response files retrieved successfully.", files));
    }

    /**
     * Delete a specific response data file.
     */
    @DeleteMapping("/response-data/{filename}")
    public ResponseEntity<ApiResponse<Void>> deleteResponseFile(
            @PathVariable String projectId,
            @PathVariable String filename) {

        responseDataService.deleteResponseFile(projectId, filename);
        return ResponseEntity.ok(
                ApiResponse.success("File deleted successfully.", null));
    }

}
