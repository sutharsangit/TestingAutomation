
package com.testpilot.execution.service;

import com.testpilot.execution.dto.TestExecutionRequest;
import com.testpilot.execution.dto.TestExecutionResult;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class TestExecutionService {

    private final HttpClient httpClient;

    private static final String BASE_URL =
            "http://localhost:8081";

    public TestExecutionService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public TestExecutionResult execute(TestExecutionRequest testCase) {

        long startTime = System.currentTimeMillis();

        try {
            String url = BASE_URL + testCase.endpoint();

            HttpRequest.Builder requestBuilder =
                    HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .timeout(Duration.ofSeconds(10))
                            .header("Content-Type", "application/json");

            String body = testCase.requestBody() == null
                    ? ""
                    : testCase.requestBody();

            switch (testCase.method().toUpperCase()) {
                case "GET" ->
                        requestBuilder.GET();

                case "POST" ->
                        requestBuilder.POST(
                                HttpRequest.BodyPublishers.ofString(body));

                case "PUT" ->
                        requestBuilder.PUT(
                                HttpRequest.BodyPublishers.ofString(body));

                case "PATCH" ->
                        requestBuilder.method(
                                "PATCH",
                                HttpRequest.BodyPublishers.ofString(body));

                case "DELETE" ->
                        requestBuilder.DELETE();

                default ->
                        throw new IllegalArgumentException(
                                "Unsupported HTTP method");
            }

            HttpResponse<String> response =
                    httpClient.send(
                            requestBuilder.build(),
                            HttpResponse.BodyHandlers.ofString());

            long responseTime =
                    System.currentTimeMillis() - startTime;

            int actualStatus = response.statusCode();

            String responseBody = response.body();

            String status;

            if (testCase.expectedStatus() == null) {
                status = "UNVERIFIED";
            } else if (testCase.expectedStatus() == actualStatus) {
                status = "PASS";
            } else {
                status = "FAIL";
            }

            return new TestExecutionResult(
                    testCase.testName(),
                    testCase.method(),
                    testCase.endpoint(),
                    testCase.expectedStatus(),
                    actualStatus,
                    status,
                    responseTime,
                    responseBody,
                    null
            );

        } catch (Exception e) {

            long responseTime =
                    System.currentTimeMillis() - startTime;

            return new TestExecutionResult(
                    testCase.testName(),
                    testCase.method(),
                    testCase.endpoint(),
                    testCase.expectedStatus(),
                    null,
                    "ERROR",
                    responseTime,
                    null,
                    e.getMessage()
            );
        }
    }
}
