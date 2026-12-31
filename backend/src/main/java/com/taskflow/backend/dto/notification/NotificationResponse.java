package com.taskflow.backend.dto.notification;

import com.taskflow.backend.enums.NotificationType;

import java.time.Instant;

public record NotificationResponse(

        Long id,

        Long projectId,

        Long taskId,

        NotificationType type,

        String message,

        boolean read,

        Instant createdAt

) {}