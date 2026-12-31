package com.taskflow.backend.dto.project;

import com.taskflow.backend.enums.ProjectRole;

import java.time.Instant;
import java.time.LocalDate;

public record ProjectResponse(

        Long id,
        String name,
        String description,
        LocalDate dueDate,
        ProjectRole currentUserRole,
        Instant createdAt,
        Instant updatedAt

) {}