package com.apimockhub.dto;

import com.apimockhub.model.ResponseSource;

/**
 * Summary returned after test data generation.
 */
public class GenerationSummary {

    private int generatedRecords;
    private int filesCreated;
    private ResponseSource responseSource;
    private String outputFolder;

    public GenerationSummary() {
    }

    public GenerationSummary(int generatedRecords, int filesCreated, ResponseSource responseSource, String outputFolder) {
        this.generatedRecords = generatedRecords;
        this.filesCreated = filesCreated;
        this.responseSource = responseSource;
        this.outputFolder = outputFolder;
    }

    public int getGeneratedRecords() {
        return generatedRecords;
    }

    public void setGeneratedRecords(int generatedRecords) {
        this.generatedRecords = generatedRecords;
    }

    public int getFilesCreated() {
        return filesCreated;
    }

    public void setFilesCreated(int filesCreated) {
        this.filesCreated = filesCreated;
    }

    public ResponseSource getResponseSource() {
        return responseSource;
    }

    public void setResponseSource(ResponseSource responseSource) {
        this.responseSource = responseSource;
    }

    public String getOutputFolder() {
        return outputFolder;
    }

    public void setOutputFolder(String outputFolder) {
        this.outputFolder = outputFolder;
    }
}
