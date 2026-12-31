package com.taskflow.backend.dto.task;

import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.enums.TaskPriority;
import com.taskflow.backend.enums.TaskType;

import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(

        Long id,
        Long projectId,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        TaskType type,
        LocalDate dueDate,
        Long createdById,
        Long assignedUserId,
        String assignedUsername,
        Long parentTaskId,
        Long version,
        Instant createdAt,
        Instant updatedAt

) {}