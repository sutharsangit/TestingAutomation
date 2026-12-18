//package com.testpilot.controller;
//
//import com.testpilot.dto.OpenApiRequest;
//import com.testpilot.dto.OpenApiResponseDTO;
//import com.testpilot.service.OpenApiParserService;
//
//import jakarta.validation.Valid;
//
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/openapi")
//public class OpenApiController {
//
//    private final OpenApiParserService openApiParserService;
//
//    public OpenApiController(OpenApiParserService openApiParserService) {
//        this.openApiParserService = openApiParserService;
//    }
//
//    @PostMapping("/parse")
//    public OpenApiResponseDTO parseSwagger(
//            @Valid @RequestBody OpenApiRequest request) {
//
//        return openApiParserService.parseSwagger(request.getUrl());
//    }
//}