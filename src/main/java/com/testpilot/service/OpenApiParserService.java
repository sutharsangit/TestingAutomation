//package com.testpilot.service;
//
//import com.testpilot.dto.ApiEndpointDTO;
//import com.testpilot.dto.OpenApiResponseDTO;
//
//import io.swagger.v3.oas.models.OpenAPI;
//import io.swagger.v3.oas.models.Operation;
//import io.swagger.v3.oas.models.PathItem;
//import io.swagger.v3.parser.OpenAPIV3Parser;
//import io.swagger.v3.parser.core.models.SwaggerParseResult;
//
//import org.springframework.stereotype.Service;
//import org.springframework.web.server.ResponseStatusException;
//import org.springframework.http.HttpStatus;
//
//import java.net.URI;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class OpenApiParserService {
//
//    public OpenApiResponseDTO parseSwagger(String url) {
//
//        // 1. Validate URL
//        URI uri;
//
//        try {
//            uri = URI.create(url);
//        } catch (IllegalArgumentException ex) {
//            throw new ResponseStatusException(
//                    HttpStatus.BAD_REQUEST, "Invalid Swagger URL");
//        }
//
//        if (!"http".equalsIgnoreCase(uri.getScheme())
//                && !"https".equalsIgnoreCase(uri.getScheme())) {
//            throw new ResponseStatusException(
//                    HttpStatus.BAD_REQUEST, "Only HTTP and HTTPS URLs are allowed");
//        }
//
//        // 2. Parse Swagger document
//        SwaggerParseResult result =
//                new OpenAPIV3Parser().readLocation(url, null, null);
//
//        OpenAPI openAPI = result.getOpenAPI();
//
//        if (openAPI == null || openAPI.getPaths() == null) {
//            throw new ResponseStatusException(
//                    HttpStatus.BAD_REQUEST,
//                    "Unable to parse OpenAPI document: " + result.getMessages());
//        }
//
//        // 3. Extract API endpoints
//        List<ApiEndpointDTO> endpoints = new ArrayList<>();
//
//        for (Map.Entry<String, PathItem> entry :
//                openAPI.getPaths().entrySet()) {
//
//            String path = entry.getKey();
//            PathItem pathItem = entry.getValue();
//
//            Map<PathItem.HttpMethod, Operation> operations =
//                    pathItem.readOperationsMap();
//
//            for (Map.Entry<PathItem.HttpMethod, Operation> operationEntry :
//                    operations.entrySet()) {
//
//                PathItem.HttpMethod method = operationEntry.getKey();
//                Operation operation = operationEntry.getValue();
//
//                // Extract parameters
//                List<String> parameters = new ArrayList<>();
//
//                if (operation.getParameters() != null) {
//                    operation.getParameters().forEach(parameter ->
//                            parameters.add(
//                                    parameter.getName() + " (" +
//                                            parameter.getIn() + ")"
//                            )
//                    );
//                }
//
//                // Extract response status codes
//                List<String> responseCodes = new ArrayList<>();
//
//                if (operation.getResponses() != null) {
//                    responseCodes.addAll(
//                            operation.getResponses().keySet()
//                    );
//                }
//
//                endpoints.add(new ApiEndpointDTO(
//                        method.name(),
//                        path,
//                        operation.getSummary(),
//                        operation.getOperationId(),
//                        parameters,
//                        responseCodes
//                ));
//            }
//        }
//
//        // 4. Return extracted information
//        String title = openAPI.getInfo() != null
//                ? openAPI.getInfo().getTitle() : "Unknown";
//
//        String version = openAPI.getInfo() != null
//                ? openAPI.getInfo().getVersion() : "Unknown";
//
//        String description = openAPI.getInfo() != null
//                ? openAPI.getInfo().getDescription() : "";
//
//        return new OpenApiResponseDTO(
//                title,
//                version,
//                description,
//                endpoints.size(),
//                endpoints
//        );
//    }
//}