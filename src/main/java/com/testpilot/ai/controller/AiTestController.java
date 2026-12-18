
package com.testpilot.ai.controller;

import com.testpilot.ai.dto.GeneratedTestCase;
import com.testpilot.ai.dto.TestCase;
import com.testpilot.ai.dto.TestCaseRequest;
import com.testpilot.ai.service.TestCaseGenerationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.Disposable;
import java.io.IOException;
import java.util.List;
import org.springframework.http.MediaType;
import com.testpilot.execution.dto.ExecutionReport;
import com.testpilot.execution.dto.TestExecutionRequest;
import com.testpilot.execution.service.TestExecutionService;
import java.util.ArrayList;


@RestController
@RequestMapping("/api/ai")
public class AiTestController {

    private final TestCaseGenerationService generationService;
    private final TestExecutionService executionService;

    public AiTestController(TestCaseGenerationService generationService, TestExecutionService executionService) {
        this.generationService = generationService;
        this.executionService = executionService;
    }

    // Existing manual prompt-based API
    @PostMapping("/generate")
    public GeneratedTestCase generate(
            @RequestBody TestCaseRequest request) {

        return generationService.generateTestCases(request.prompt());
    }

    // New OpenAPI-based API
    @PostMapping("/generate-from-openapi")
    public GeneratedTestCase generateFromOpenApi()
            throws IOException {

        return generationService.generateTestCasesFromOpenApi();
    }
    @PostMapping("/generate-structured")
    public List<TestCase> generateStructured() throws IOException {
        return generationService.generateStructuredTestCasesFromOpenApi();
    }
    @GetMapping(
            value = "/generate-structured/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public SseEmitter streamStructured() throws IOException {

        SseEmitter emitter = new SseEmitter(180000L);

        StringBuilder fullResponse = new StringBuilder();

        Disposable subscription =
                generationService.streamStructuredTestCasesFromOpenApi()
                        .subscribe(
                                chunk -> {
                                    try {
                                        fullResponse.append(chunk);

                                        emitter.send(
                                                SseEmitter.event()
                                                        .name("chunk")
                                                        .data(chunk)
                                        );

                                    } catch (IOException e) {
                                        emitter.completeWithError(e);
                                    }
                                },
                                emitter::completeWithError,
                                () -> {
                                    try {
                                        List<TestCase> testCases =
                                                generationService.parseGeneratedTestCases(
                                                        fullResponse.toString()
                                                );

                                        emitter.send(
                                                SseEmitter.event()
                                                        .name("complete")
                                                        .data(testCases)
                                        );

                                        emitter.complete();

                                    } catch (Exception e) {
                                        emitter.completeWithError(e);
                                    }
                                }
                        );

        emitter.onCompletion(subscription::dispose);
        emitter.onTimeout(subscription::dispose);

        return emitter;
    }
    @PostMapping("/generate-and-execute")
    public ExecutionReport generateAndExecute() throws IOException {

        // 1. Generate test cases using AI
        List<TestCase> testCases =
                generationService.generateStructuredTestCasesFromOpenApi();

        // 2. Prepare approved GET requests
        List<TestExecutionRequest> requests = new ArrayList<>();

        for (TestCase testCase : testCases) {

            if (testCase.method() == null
                    || !"GET".equalsIgnoreCase(testCase.method())) {
                continue;
            }

            if (testCase.endpoint() == null
                    || testCase.endpoint().contains("{")) {
                continue;
            }

            requests.add(new TestExecutionRequest(
                    testCase.testName(),
                    testCase.method(),
                    testCase.endpoint(),
                    testCase.requestBody(),
                    testCase.expectedStatus()
            ));
        }

        // 3. Execute requests and return report
        long startTime = System.currentTimeMillis();

        List<com.testpilot.execution.dto.TestExecutionResult> results =
                requests.stream()
                        .map(executionService::execute)
                        .toList();

        int total = results.size();

        int passed = (int) results.stream()
                .filter(r -> "PASS".equals(r.status())).count();

        int failed = (int) results.stream()
                .filter(r -> "FAIL".equals(r.status())).count();

        int unverified = (int) results.stream()
                .filter(r -> "UNVERIFIED".equals(r.status())).count();

        int errors = (int) results.stream()
                .filter(r -> "ERROR".equals(r.status())).count();

        int verified = passed + failed;

        double passRate = verified == 0
                ? 0.0
                : passed * 100.0 / verified;

        long executionTime = System.currentTimeMillis() - startTime;

        return new ExecutionReport(
                total, passed, failed, unverified, errors,
                passRate, executionTime, results
        );
    }

}
