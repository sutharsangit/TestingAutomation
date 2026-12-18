package com.testpilot.dto;

import java.util.List;

public record ApiEndpointDTO(
        String method,
        String path,
        String summary,
        String operationId,
        List<String> parameters,
        List<String> responseCodes
) {
}