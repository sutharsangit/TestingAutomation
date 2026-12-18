
package com.testpilot.ai.service;
import com.fasterxml.jackson.core.type.TypeReference;
import reactor.core.publisher.Flux;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.testpilot.ai.dto.GeneratedTestCase;
import com.testpilot.openapi.dto.ApiEndpoint;
import com.testpilot.openapi.service.OpenApiParserService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import com.testpilot.ai.dto.TestCase;
import org.springframework.core.ParameterizedTypeReference;
import java.util.List;

import java.io.IOException;
import java.util.List;

@Service
public class TestCaseGenerationService {

    private final ChatClient chatClient;
    private final OpenApiParserService openApiParserService;
    private final ObjectMapper objectMapper;

    public TestCaseGenerationService(
            ChatClient chatClient,
            OpenApiParserService openApiParserService,
            ObjectMapper objectMapper) {

        this.chatClient = chatClient;
        this.openApiParserService = openApiParserService;
        this.objectMapper = objectMapper;
    }

    // Existing manual prompt-based generation
    public GeneratedTestCase generateTestCases(String userPrompt) {

        String response = chatClient.prompt()
                .system("""
                        You are an experienced API testing engineer.
                        Help developers understand API testing.
                        Generate clear, practical test scenarios.
                        Do not execute any API requests.
                        """)
                .user(userPrompt)
                .call()
                .content();

        return new GeneratedTestCase(response);
    }

    // New OpenAPI-based generation
    public GeneratedTestCase generateTestCasesFromOpenApi()
            throws IOException {

        // 1. Parse the OpenAPI specification
        List<ApiEndpoint> endpoints =
                openApiParserService.parseOpenApi();

        // 2. Convert parsed endpoints into JSON
        String apiSpecification =
                objectMapper.writeValueAsString(endpoints);

        // 3. Send actual API information to the LLM
        String response = chatClient.prompt()
                .system("""
        You are an API testing engineer.

        Generate only 3 test scenarios for each supplied endpoint.

        Include:
        1. One positive test
        2. One negative test
        3. One validation test

        Use only the supplied API specification.
        Do not invent endpoints or fields.
        Do not execute requests.

        Keep the response concise.
        """).user(u -> u.text("""
        Generate test scenarios for these API endpoints:

        {apiSpecification}
        """).param("apiSpecification", apiSpecification))
                .call()
                .content();

        return new GeneratedTestCase(response);
    }

    public List<TestCase> generateStructuredTestCasesFromOpenApi()
            throws IOException {

        List<ApiEndpoint> endpoints =
                openApiParserService.parseOpenApi();

        String apiSpecification =
                objectMapper.writeValueAsString(endpoints);

        return chatClient.prompt()
                .system("""
                    You are an API testing engineer.

                    Generate API test cases using only
                    the supplied OpenAPI specification.

                    Return a JSON array of objects.

                    Each object must contain:
                    - testName
                    - method
                    - endpoint
                    - category
                    - requestBody
                    - expectedStatus
                    - expectedBehavior

                    Categories: POSITIVE, NEGATIVE, VALIDATION.

                    Do not invent endpoints or request fields.
                    Do not assume undocumented validation rules.
                    If expected status is unspecified, use null.
                    Return JSON only.
                    Do not execute API requests.
                    """)
                .user(u -> u.text("""
                    Generate test cases for these API endpoints:

                    {apiSpecification}
                    """).param("apiSpecification", apiSpecification))
                .call()
                .entity(new ParameterizedTypeReference<List<TestCase>>() {});
    }
    public Flux<String> streamStructuredTestCasesFromOpenApi()
            throws IOException {

        List<ApiEndpoint> endpoints =
                openApiParserService.parseOpenApi()
                        .stream()
                        .limit(2)
                        .toList();

        String apiSpecification =
                objectMapper.writeValueAsString(endpoints);

        return chatClient.prompt()
                .system("""
                    You are an API testing engineer.

                    Generate API test cases using only
                    the supplied OpenAPI specification.

                    Return a JSON array.

                    Each object must contain:
                    - testName
                    - method
                    - endpoint
                    - category
                    - requestBody
                    - expectedStatus
                    - expectedBehavior

                    Categories: POSITIVE, NEGATIVE, VALIDATION.

                    Do not invent endpoints or request fields.
                    Do not assume undocumented validation rules.
                    Use null when expected status is unspecified.
                    Return JSON only.
                    Do not execute API requests.
                    Keep the response concise.
                    """)
                .user(u -> u.text("""
                    Generate test cases for these endpoints:

                    {apiSpecification}
                    """).param("apiSpecification", apiSpecification))
                .stream()
                .content();
    }
    public List<TestCase> parseGeneratedTestCases(String response)
            throws JsonProcessingException {

        return objectMapper.readValue(
                response,
                new TypeReference<List<TestCase>>() {}
        );
    }

}
