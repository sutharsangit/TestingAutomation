package com.testpilot.dto;

import jakarta.validation.constraints.NotBlank;

public class OpenApiRequest {

    @NotBlank(message = "Swagger URL is required")
    private String url;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}