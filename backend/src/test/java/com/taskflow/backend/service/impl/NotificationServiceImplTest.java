package com.taskflow.backend.service.impl;

import com.taskflow.backend.entity.Notification;

import com.taskflow.backend.exception.ResourceNotFoundException;

import com.taskflow.backend.repository.NotificationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @Test
    void shouldMarkOwnNotificationAsRead() {

        // Arrange

        Long notificationId = 1L;

        Long userId = 2L;

        Notification notification = new Notification();

        notification.setRead(false);

        when(notificationRepository.findByIdAndRecipientId(
                notificationId,
                userId
        )).thenReturn(Optional.of(notification));

        // Act

        notificationService.markAsRead(
                notificationId,
                userId
        );

        // Assert

        assertTrue(notification.isRead());

        verify(notificationRepository)
                .findByIdAndRecipientId(
                        notificationId,
                        userId
                );
    }

    @Test
    void shouldRejectNotificationBelongingToAnotherUser() {

        // Arrange

        Long notificationId = 1L;

        Long anotherUserId = 3L;

        when(notificationRepository.findByIdAndRecipientId(
                notificationId,
                anotherUserId
        )).thenReturn(Optional.empty());

        // Act + Assert

        assertThrows(

                ResourceNotFoundException.class,

                () -> notificationService.markAsRead(
                        notificationId,
                        anotherUserId
                )
        );
    }

    @Test
    void shouldHandleAlreadyReadNotification() {

        Notification notification = new Notification();

        notification.setRead(true);

        when(notificationRepository.findByIdAndRecipientId(
                1L,
                2L
        )).thenReturn(Optional.of(notification));

        notificationService.markAsRead(1L, 2L);

        assertTrue(notification.isRead());
    }
}