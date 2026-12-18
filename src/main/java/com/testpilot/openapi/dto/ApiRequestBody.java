
package com.testpilot.openapi.dto;

import java.util.List;

public record ApiRequestBody(
        boolean required,
        String contentType,
        List<ApiSchemaField> fields
) {
}
