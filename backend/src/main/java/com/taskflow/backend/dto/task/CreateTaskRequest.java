package com.taskflow.backend.dto.task;

import com.taskflow.backend.enums.TaskPriority;
import com.taskflow.backend.enums.TaskType;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateTaskRequest(

        @NotBlank
        @Size(max = 200)
        String title,

        @Size(max = 10000)
        String description,

        @NotNull
        TaskPriority priority,

        @NotNull
        TaskType type,

        LocalDate dueDate,

        @Positive
        Long assignedUserId,

        @Positive
        Long parentTaskId

) {}