
package com.testpilot.execution.controller;

import com.testpilot.ai.dto.TestCase;
import com.testpilot.execution.dto.ExecutionReport;
import com.testpilot.execution.dto.TestExecutionRequest;
import com.testpilot.execution.dto.TestExecutionResult;
import com.testpilot.execution.service.TestExecutionService;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/execution")
public class TestExecutionController {

    private final TestExecutionService executionService;

    public TestExecutionController(TestExecutionService executionService) {
        this.executionService = executionService;
    }

    @PostMapping("/run")
    public TestExecutionResult execute(
            @RequestBody TestExecutionRequest request) {
        return executionService.execute(request);
    }

    @PostMapping("/run-batch")
    public ExecutionReport executeBatch(
            @RequestBody List<TestExecutionRequest> requests) {
        return buildReport(requests);
    }

    @PostMapping("/run-generated")
    public ExecutionReport executeGenerated(
            @RequestBody List<TestCase> testCases) {

        List<TestExecutionRequest> approvedRequests = new ArrayList<>();

        for (TestCase testCase : testCases) {

            if (testCase.method() == null
                    || !"GET".equalsIgnoreCase(testCase.method())) {
                continue;
            }

            if (testCase.endpoint() == null
                    || testCase.endpoint().contains("{")) {
                continue;
            }

            approvedRequests.add(new TestExecutionRequest(
                    testCase.testName(),
                    testCase.method(),
                    testCase.endpoint(),
                    testCase.requestBody(),
                    testCase.expectedStatus()
            ));
        }

        return buildReport(approvedRequests);
    }

    private ExecutionReport buildReport(
            List<TestExecutionRequest> requests) {

        long startTime = System.currentTimeMillis();

        List<TestExecutionResult> results = requests.stream()
                .map(executionService::execute)
                .toList();

        int total = results.size();

        int passed = (int) results.stream()
                .filter(r -> "PASS".equals(r.status()))
                .count();

        int failed = (int) results.stream()
                .filter(r -> "FAIL".equals(r.status()))
                .count();

        int unverified = (int) results.stream()
                .filter(r -> "UNVERIFIED".equals(r.status()))
                .count();

        int errors = (int) results.stream()
                .filter(r -> "ERROR".equals(r.status()))
                .count();

        int verified = passed + failed;

        double passRate = verified == 0
                ? 0.0
                : (passed * 100.0) / verified;

        long executionTime = System.currentTimeMillis() - startTime;

        return new ExecutionReport(
                total, passed, failed, unverified, errors,
                passRate, executionTime, results
        );
    }
}
