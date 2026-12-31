package com.taskflow.backend.dto.task;

import com.taskflow.backend.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateTaskStatusRequest(

        @NotNull
        TaskStatus status,

        @NotNull
        @PositiveOrZero
        Long version

) {}