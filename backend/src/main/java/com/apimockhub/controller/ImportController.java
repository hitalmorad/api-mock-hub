package com.apimockhub.controller;

import com.apimockhub.dto.ApiResponse;
import com.apimockhub.dto.OpenApiImportResult;
import com.apimockhub.service.ImportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for OpenAPI file import.
 */
@RestController
@RequestMapping("/api/projects")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }

    /**
     * Upload and parse an OpenAPI specification file.
     *
     * @param file the OpenAPI file (.yaml, .yml, .json)
     * @return parsed API summary with discovered endpoints
     */
    @PostMapping("/import")
    public ResponseEntity<ApiResponse<OpenApiImportResult>> importOpenApi(
            @RequestParam("file") MultipartFile file) {

        OpenApiImportResult result = importService.importOpenApi(file);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success("OpenAPI specification parsed successfully.", result));
    }
}
