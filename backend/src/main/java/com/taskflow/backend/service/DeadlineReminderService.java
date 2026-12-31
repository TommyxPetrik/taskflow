package com.taskflow.backend.service;

import com.taskflow.backend.entity.Task;
import com.taskflow.backend.entity.User;

import com.taskflow.backend.enums.TaskStatus;

import com.taskflow.backend.event.NotificationCreatedEvent;

import com.taskflow.backend.repository.NotificationRepository;
import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.ProjectMemberRepository;

import com.taskflow.backend.strategy.DeadlineReminderStrategy;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeadlineReminderService {

    private final TaskRepository taskRepository;

    private final ProjectRepository projectRepository;

    private final ProjectMemberRepository memberRepository;

    private final NotificationRepository notificationRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final List<DeadlineReminderStrategy> strategies;

    @Transactional
    public void processTask(

            Long projectId,

            Long taskId,

            LocalDate today

    ) {

        // 1. Lock project

        if (projectRepository
                .findByIdForUpdate(projectId)
                .isEmpty()) {

            return;
        }

        // 2. Find task

        Task task = taskRepository
                .findByIdAndProjectId(
                        taskId,
                        projectId
                )
                .orElse(null);

        if (task == null) {
            return;
        }

        // 3. Validate task

        if (task.getDueDate() == null ||

                task.getAssignedUser() == null ||

                task.getStatus() == TaskStatus.DONE ||

                task.getStatus() == TaskStatus.CANCELLED) {

            return;
        }

        User recipient = task.getAssignedUser();

        if (!recipient.isEnabled()) {
            return;
        }

        // 4. Verify project membership

        if (!memberRepository
                .existsByProjectIdAndUserId(

                        projectId,

                        recipient.getId()

                )) {

            return;
        }

        // 5. Select appropriate strategy

        for (DeadlineReminderStrategy strategy : strategies) {

            if (!strategy.matches(
                    task.getDueDate(),
                    today
            )) {

                continue;
            }

            // 6. Insert notification

            int inserted =
                    notificationRepository.insertDeadlineReminder(

                            recipient.getId(),

                            task.getId(),

                            strategy.getType().name(),

                            strategy.getMessage(
                                    task.getDueDate(),
                                    today
                            ),

                            task.getDueDate()
                    );

            // 7. Publish WebSocket event

            if (inserted == 1) {

                eventPublisher.publishEvent(
                        new NotificationCreatedEvent(
                                recipient.getId()
                        )
                );

                log.info(

                        "Deadline reminder created: task={}, user={}, type={}",

                        task.getId(),

                        recipient.getId(),

                        strategy.getType()
                );
            }
        }
    }
}