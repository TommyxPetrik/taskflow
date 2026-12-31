package com.taskflow.backend.dto.task;

import jakarta.validation.constraints.*;

public record AssignTaskRequest(

        @Positive
        Long assignedUserId,

        @NotNull
        @PositiveOrZero
        Long version

) {}