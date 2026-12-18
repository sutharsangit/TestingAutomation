package com.testpilot.execution.dto;

public record TestExecutionResult(
        String testName,
        String method,
        String endpoint,
        Integer expectedStatus,
        Integer actualStatus,
        String status,
        long responseTimeMs,
        String responseBody,
        String errorMessage
) {}