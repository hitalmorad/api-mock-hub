package com.apimockhub.service;

import com.apimockhub.constant.ApplicationConstants;
import com.apimockhub.dto.GenerationSummary;
import com.apimockhub.exception.ProjectNotFoundException;
import com.apimockhub.model.MockProject;
import com.apimockhub.model.ResponseSource;
import com.apimockhub.storage.CsvWriter;
import com.apimockhub.storage.ExcelWriter;
import com.apimockhub.storage.JsonWriter;
import com.apimockhub.workspace.WorkspaceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Generates sample test data directly into a project's responses folder.
 * Delegates file writing to shared writers (ExcelWriter, CsvWriter, JsonWriter).
 */
@Service
public class TestDataService {

    private static final Logger log = LoggerFactory.getLogger(TestDataService.class);

    private final WorkspaceManager workspaceManager;
    private final TestDataGenerator dataGenerator;
    private final ExcelWriter excelWriter;
    private final CsvWriter csvWriter;
    private final JsonWriter jsonWriter;

    public TestDataService(WorkspaceManager workspaceManager, TestDataGenerator dataGenerator,
                           ExcelWriter excelWriter, CsvWriter csvWriter, JsonWriter jsonWriter) {
        this.workspaceManager = workspaceManager;
        this.dataGenerator = dataGenerator;
        this.excelWriter = excelWriter;
        this.csvWriter = csvWriter;
        this.jsonWriter = jsonWriter;
    }

    /**
     * Generate test data directly into the project's responses folder.
     *
     * @return generation summary with record count and file details
     */
    public GenerationSummary generateForProject(String projectId, int numberOfRecords) {
        if (!workspaceManager.projectExists(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }

        MockProject project = workspaceManager.loadProjectConfig(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));

        Path responsesDir = workspaceManager.getProjectDir(projectId)
                .resolve(ApplicationConstants.RESPONSES_DIR);

        String lookupField = project.getLookupField();
        ResponseSource source = project.getResponseSource();

        List<String> filesCreated = switch (source) {
            case EXCEL -> generateExcel(responsesDir, lookupField, numberOfRecords);
            case CSV -> generateCsv(responsesDir, lookupField, numberOfRecords);
            case JSON -> generateJsonRepository(responsesDir, lookupField, numberOfRecords);
        };

        log.info("Generated {} files ({} records) for project {}", filesCreated.size(), numberOfRecords, projectId);

        return new GenerationSummary(numberOfRecords, filesCreated.size(), source, "responses/");
    }

    private List<String> generateExcel(Path responsesDir, String lookupField, int numberOfRecords) {
        String[] headers = dataGenerator.getFlatHeaders(lookupField);
        List<Map<String, String>> records = new ArrayList<>();

        for (int i = 1; i <= numberOfRecords; i++) {
            records.add(dataGenerator.generateFlatRecord(lookupField, i));
        }

        String filename = "data.xlsx";
        excelWriter.write(responsesDir.resolve(filename), headers, records);
        return List.of(filename);
    }

    private List<String> generateCsv(Path responsesDir, String lookupField, int numberOfRecords) {
        String[] headers = dataGenerator.getFlatHeaders(lookupField);
        List<Map<String, String>> records = new ArrayList<>();

        for (int i = 1; i <= numberOfRecords; i++) {
            records.add(dataGenerator.generateFlatRecord(lookupField, i));
        }

        String filename = "data.csv";
        csvWriter.write(responsesDir.resolve(filename), headers, records);
        return List.of(filename);
    }

    private List<String> generateJsonRepository(Path responsesDir, String lookupField, int numberOfRecords) {
        List<String> generatedFiles = new ArrayList<>();

        for (int i = 1; i <= numberOfRecords; i++) {
            Map<String, Object> record = dataGenerator.generateRichRecord(lookupField, i);
            String lookupValue = (String) record.get(lookupField);
            String filename = lookupValue + ".json";

            jsonWriter.write(responsesDir.resolve(filename), record);
            generatedFiles.add(filename);
        }

        return generatedFiles;
    }
}
