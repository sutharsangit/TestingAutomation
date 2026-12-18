
package com.testpilot.ai.dto;
public record TestCase(
        String testName,
        String method,
        String endpoint,
        String category,
        String requestBody,
        Integer expectedStatus,
        String expectedBehavior
) {}
