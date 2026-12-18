
package com.testpilot.openapi.controller;

import com.testpilot.openapi.dto.ApiEndpoint;
import com.testpilot.openapi.service.OpenApiParserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/openapi")
public class OpenApiController {

    private final OpenApiParserService openApiParserService;

    public OpenApiController(OpenApiParserService openApiParserService) {
        this.openApiParserService = openApiParserService;
    }

    @GetMapping("/parse")
    public List<ApiEndpoint> parseOpenApi() throws IOException {
        return openApiParserService.parseOpenApi();
    }
}
