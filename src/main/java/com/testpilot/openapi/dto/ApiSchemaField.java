
package com.testpilot.openapi.dto;

public record ApiSchemaField(
        String name,
        String type,
        String format,
        boolean required,
        String description
) {
}
