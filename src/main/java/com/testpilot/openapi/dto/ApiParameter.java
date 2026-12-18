
package com.testpilot.openapi.dto;

public record ApiParameter(
        String name,
        String location,
        String type,
        boolean required
) {
}
