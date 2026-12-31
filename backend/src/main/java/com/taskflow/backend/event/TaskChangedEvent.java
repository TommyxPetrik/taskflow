package com.taskflow.backend.event;

import com.taskflow.backend.enums.TaskHistoryAction;

public record TaskChangedEvent(

        Long taskId,
        Long changedById,
        TaskHistoryAction action,
        String fieldName,
        String oldValue,
        String newValue

) {}