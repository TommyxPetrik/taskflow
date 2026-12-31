package com.taskflow.backend.dto.history;

import com.taskflow.backend.enums.TaskHistoryAction;

import java.time.Instant;

public record TaskHistoryResponse(

        Long id,
        Long taskId,
        Long changedById,
        String changedByUsername,
        TaskHistoryAction action,
        String fieldName,
        String oldValue,
        String newValue,
        Instant createdAt

) {}