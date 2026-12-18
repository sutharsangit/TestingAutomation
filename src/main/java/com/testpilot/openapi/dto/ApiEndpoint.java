
package com.testpilot.openapi.dto;

import java.util.List;

public record ApiEndpoint(
        String path,
        String method,
        String summary,
        String operationId,
        List<ApiParameter> parameters,
        ApiRequestBody requestBody,
        List<String> responseCodes
) {
}
