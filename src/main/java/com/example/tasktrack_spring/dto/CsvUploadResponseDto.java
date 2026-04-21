package com.example.tasktrack_spring.dto;

import java.util.ArrayList;
import java.util.List;

public class CsvUploadResponseDto {

    private int totalRows;
    private int successCount;
    private int failureCount;
    private List<CsvRowResultDto> results = new ArrayList<>();

    public int getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public void setFailureCount(int failureCount) {
        this.failureCount = failureCount;
    }

    public List<CsvRowResultDto> getResults() {
        return results;
    }

    public void setResults(List<CsvRowResultDto> results) {
        this.results = results;
    }
}
