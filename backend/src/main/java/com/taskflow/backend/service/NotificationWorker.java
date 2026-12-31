package com.taskflow.backend.service;

import com.taskflow.backend.entity.Notification;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.enums.NotificationType;
import com.taskflow.backend.event.TaskAssignedEvent;
import com.taskflow.backend.repository.NotificationRepository;
import com.taskflow.backend.repository.ProjectMemberRepository;
import com.taskflow.backend.repository.TaskRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.context.ApplicationEventPublisher;
import com.taskflow.backend.event.NotificationCreatedEvent;
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationWorker {

    private final NotificationRepository notificationRepository;

    private final TaskRepository taskRepository;

    private final ProjectMemberRepository memberRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Async("notificationExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createAssignmentNotification(
            TaskAssignedEvent event
    ) {

        log.info(
                "Processing notification on thread: {}",
                Thread.currentThread().getName()
        );

        if (event.assignedUserId() == null ||
                event.assignedUserId().equals(event.assignedById())) {
            return;
        }

        Task task = taskRepository
                .findById(event.taskId())
                .orElse(null);

        if (task == null ||
                task.getAssignedUser() == null ||
                !task.getAssignedUser().getId()
                        .equals(event.assignedUserId())) {
            return;
        }

        boolean isMember =
                memberRepository.existsByProjectIdAndUserId(
                        task.getProject().getId(),
                        event.assignedUserId()
                );

        if (!isMember) {
            return;
        }

        Notification notification = new Notification();

        notification.setRecipient(
                task.getAssignedUser()
        );

        notification.setTask(task);

        notification.setType(
                NotificationType.TASK_ASSIGNED
        );

        notification.setMessage(
                "A new task has been assigned to you."
        );

        notificationRepository.save(notification);

        eventPublisher.publishEvent(
                new NotificationCreatedEvent(
                        event.assignedUserId()
                )
        );
        log.info(
                "Notification created for user {}",
                event.assignedUserId()
        );
    }
}