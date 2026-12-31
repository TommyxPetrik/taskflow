package com.taskflow.backend.dto.notification;

import java.util.List;

public record NotificationsResponse(

        List<NotificationResponse> content,

        long unreadCount

) {}