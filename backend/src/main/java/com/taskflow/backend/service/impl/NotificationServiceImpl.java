package com.taskflow.backend.service.impl;

import com.taskflow.backend.dto.notification.NotificationResponse;
import com.taskflow.backend.dto.notification.NotificationsResponse;
import com.taskflow.backend.entity.Notification;
import com.taskflow.backend.exception.ResourceNotFoundException;
import com.taskflow.backend.repository.NotificationRepository;
import com.taskflow.backend.service.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl
        implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    @Transactional(readOnly = true)
    public NotificationsResponse getNotifications(
            Long userId
    ) {

        List<NotificationResponse> notifications =
                notificationRepository
                        .findTop20ByRecipientIdOrderByCreatedAtDescIdDesc(
                                userId
                        )
                        .stream()
                        .map(this::toResponse)
                        .toList();

        long unreadCount =
                notificationRepository
                        .countByRecipientIdAndReadFalse(userId);

        return new NotificationsResponse(
                notifications,
                unreadCount
        );
    }

    @Override
    @Transactional
    public void markAsRead(
            Long notificationId,
            Long userId
    ) {

        Notification notification =
                notificationRepository
                        .findByIdAndRecipientId(
                                notificationId,
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found"
                                )
                        );

        notification.setRead(true);
    }

    private NotificationResponse toResponse(
            Notification notification
    ) {

        return new NotificationResponse(

                notification.getId(),

                notification.getTask()
                        .getProject().getId(),

                notification.getTask().getId(),

                notification.getType(),

                notification.getMessage(),

                notification.isRead(),

                notification.getCreatedAt()
        );
    }
}