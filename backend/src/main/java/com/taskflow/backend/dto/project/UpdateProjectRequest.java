package com.taskflow.backend.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateProjectRequest(

        @NotBlank(message = "Project name is required")
        @Size(max = 150)
        String name,

        @Size(max = 5000)
        String description,

        LocalDate dueDate

) {}