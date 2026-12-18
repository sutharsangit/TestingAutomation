package com.testpilot.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestPilotController {

    @GetMapping("/api/health")
    public String healthCheck() {
        return "TestPilot AI is running!";
    }
}