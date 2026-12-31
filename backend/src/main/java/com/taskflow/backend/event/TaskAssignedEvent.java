package com.taskflow.backend.event;

public record TaskAssignedEvent(

        Long taskId,

        Long assignedUserId,

        Long assignedById

) {}