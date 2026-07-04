package com.quranhifd.backend.identity.infrastructure.in.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "API for health checks and application status.")
public class HealthController {

    @GetMapping
    @Operation(summary = "Get system health status", description = "Simple health check endpoint returning UP if the service is running.")
    @ApiResponse(responseCode = "200", description = "System is up and running.")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
