package com.testpilot.execution.dto;

public record TestExecutionRequest(
        String testName,
        String method,
        String endpoint,
        String requestBody,
        Integer expectedStatus
) {}