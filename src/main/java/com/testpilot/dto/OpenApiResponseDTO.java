package com.testpilot.dto;

import java.util.List;

public record OpenApiResponseDTO(
        String title,
        String version,
        String description,
        int totalEndpoints,
        List<ApiEndpointDTO> endpoints
) {
}