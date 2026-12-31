package com.taskflow.backend.controller;

import com.taskflow.backend.dto.notification.NotificationsResponse;
import com.taskflow.backend.security.CustomUserDetails;
import com.taskflow.backend.service.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(
        name = "Notification",
        description = "Project and task statistics"
)
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public NotificationsResponse getNotifications(

            @AuthenticationPrincipal
            CustomUserDetails user

    ) {

        return notificationService.getNotifications(
                user.getId()
        );
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(

            @PathVariable Long notificationId,

            @AuthenticationPrincipal
            CustomUserDetails user

    ) {

        notificationService.markAsRead(
                notificationId,
                user.getId()
        );

        return ResponseEntity.noContent().build();
    }
}