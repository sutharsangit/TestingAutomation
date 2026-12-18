
package com.testpilot.execution.dto;

import java.util.List;

public record ExecutionReport(
        int totalTests,
        int passed,
        int failed,
        int unverified,
        int errors,
        double passRate,
        long totalExecutionTimeMs,
        List<TestExecutionResult> results
) {}
