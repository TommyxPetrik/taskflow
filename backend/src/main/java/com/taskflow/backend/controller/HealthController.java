package com.taskflow.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(
        name = "Health",
        description = "Project and task statistics"
)
@RestController
public class HealthController {

    @GetMapping("/api/health")
    public String healthCheck() {
        return "TaskFlow backend is running!";
    }
}