
package com.testpilot.openapi.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.testpilot.openapi.dto.ApiEndpoint;
import com.testpilot.openapi.dto.ApiParameter;
import com.testpilot.openapi.dto.ApiRequestBody;
import com.testpilot.openapi.dto.ApiSchemaField;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OpenApiParserService {

    private final ObjectMapper objectMapper;

    public OpenApiParserService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<ApiEndpoint> parseOpenApi() throws IOException {

        ClassPathResource resource =
                new ClassPathResource("openapi/openapi.json");

        JsonNode root = objectMapper.readTree(resource.getInputStream());
        JsonNode paths = root.path("paths");

        List<ApiEndpoint> endpoints = new ArrayList<>();

        Set<String> httpMethods = Set.of(
                "get", "post", "put", "patch",
                "delete", "options", "head", "trace"
        );

        paths.fields().forEachRemaining(pathEntry -> {

            String path = pathEntry.getKey();
            JsonNode pathItem = pathEntry.getValue();

            pathItem.fields().forEachRemaining(methodEntry -> {

                String method = methodEntry.getKey().toLowerCase();

                if (!httpMethods.contains(method)) {
                    return;
                }

                JsonNode operation = methodEntry.getValue();

                String summary =
                        operation.path("summary").asText("");

                String operationId =
                        operation.path("operationId").asText("");

                List<ApiParameter> parameters =
                        extractParameters(pathItem, operation);

                ApiRequestBody requestBody =
                        extractRequestBody(root, operation);

                List<String> responseCodes =
                        extractResponseCodes(operation);

                endpoints.add(new ApiEndpoint(
                        path,
                        method.toUpperCase(),
                        summary,
                        operationId,
                        parameters,
                        requestBody,
                        responseCodes
                ));
            });
        });

        return endpoints;
    }

    // ---------------- PARAMETERS ----------------

    private List<ApiParameter> extractParameters(
            JsonNode pathItem,
            JsonNode operation) {

        Map<String, ApiParameter> parameterMap =
                new LinkedHashMap<>();

        addParameters(parameterMap, pathItem.path("parameters"));
        addParameters(parameterMap, operation.path("parameters"));

        return new ArrayList<>(parameterMap.values());
    }

    private void addParameters(
            Map<String, ApiParameter> parameterMap,
            JsonNode parametersNode) {

        if (!parametersNode.isArray()) {
            return;
        }

        for (JsonNode parameter : parametersNode) {

            String name = parameter.path("name").asText("");
            String location = parameter.path("in").asText("");

            if (name.isBlank() || location.isBlank()) {
                continue;
            }

            JsonNode schema = parameter.path("schema");

            String type = schema.path("type").asText("unknown");

            boolean required =
                    parameter.path("required").asBoolean(false);

            ApiParameter apiParameter = new ApiParameter(
                    name,
                    location,
                    type,
                    required
            );

            parameterMap.put(
                    location + ":" + name,
                    apiParameter
            );
        }
    }

    // ---------------- REQUEST BODY ----------------

    private ApiRequestBody extractRequestBody(
            JsonNode root,
            JsonNode operation) {

        JsonNode requestBody = operation.path("requestBody");

        if (requestBody.isMissingNode()) {
            return null;
        }

        requestBody = resolveReference(root, requestBody);

        boolean required =
                requestBody.path("required").asBoolean(false);

        JsonNode content = requestBody.path("content");

        if (!content.isObject() || content.isEmpty()) {
            return new ApiRequestBody(
                    required,
                    "",
                    List.of()
            );
        }

        Iterator<String> contentTypes = content.fieldNames();

        String contentType = contentTypes.next();

        JsonNode mediaType = content.path(contentType);
        JsonNode schema = mediaType.path("schema");

        schema = resolveReference(root, schema);

        List<ApiSchemaField> fields =
                extractSchemaFields(root, schema);

        return new ApiRequestBody(
                required,
                contentType,
                fields
        );
    }

    private List<ApiSchemaField> extractSchemaFields(
            JsonNode root,
            JsonNode schema) {

        List<ApiSchemaField> fields = new ArrayList<>();

        schema = resolveReference(root, schema);

        JsonNode properties = schema.path("properties");
        JsonNode requiredFields = schema.path("required");

        if (!properties.isObject()) {
            return fields;
        }

        properties.fields().forEachRemaining(entry -> {

            String fieldName = entry.getKey();
            JsonNode fieldSchema =
                    resolveReference(root, entry.getValue());

            String type = fieldSchema.path("type")
                    .asText("unknown");

            String format = fieldSchema.path("format")
                    .asText("");

            String description = fieldSchema.path("description")
                    .asText("");

            boolean required = false;

            if (requiredFields.isArray()) {
                for (JsonNode requiredField : requiredFields) {
                    if (fieldName.equals(requiredField.asText())) {
                        required = true;
                        break;
                    }
                }
            }

            fields.add(new ApiSchemaField(
                    fieldName,
                    type,
                    format,
                    required,
                    description
            ));
        });

        return fields;
    }

    // ---------------- SCHEMA REFERENCES ----------------

    private JsonNode resolveReference(
            JsonNode root,
            JsonNode node) {

        Set<String> visited = new LinkedHashSet<>();

        while (node.has("$ref")) {

            String reference = node.path("$ref").asText();

            if (!visited.add(reference)) {
                break;
            }

            if (!reference.startsWith("#/")) {
                break;
            }

            String pointer = reference.substring(2);

            JsonNode resolved = root.at("/" + pointer);

            if (resolved.isMissingNode()) {
                break;
            }

            node = resolved;
        }

        return node;
    }

    // ---------------- RESPONSE CODES ----------------

    private List<String> extractResponseCodes(
            JsonNode operation) {

        List<String> responseCodes = new ArrayList<>();

        JsonNode responses = operation.path("responses");

        if (!responses.isObject()) {
            return responseCodes;
        }

        responses.fieldNames().forEachRemaining(
                responseCodes::add
        );

        return responseCodes;
    }
}
