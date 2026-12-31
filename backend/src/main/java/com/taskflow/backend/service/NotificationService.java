package com.taskflow.backend.service;

import com.taskflow.backend.dto.notification.NotificationsResponse;

public interface NotificationService {

    NotificationsResponse getNotifications(Long userId);

    void markAsRead(Long notificationId, Long userId);
}