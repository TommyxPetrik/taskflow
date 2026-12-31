package com.taskflow.backend.service;

import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.entity.User;

import com.taskflow.backend.enums.TaskStatus;

import com.taskflow.backend.event.NotificationCreatedEvent;

import com.taskflow.backend.repository.NotificationRepository;
import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.ProjectMemberRepository;
import com.taskflow.backend.repository.TaskRepository;

import com.taskflow.backend.strategy.ApproachingDeadlineStrategy;
import com.taskflow.backend.strategy.OverdueDeadlineStrategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeadlineReminderServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository memberRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private DeadlineReminderService reminderService;

    private final LocalDate today =
            LocalDate.of(2027, 1, 10);

    private final Long projectId = 1L;

    private final Long taskId = 5L;

    private final Long userId = 2L;

    @BeforeEach
    void setUp() {

        reminderService = new DeadlineReminderService(

                taskRepository,

                projectRepository,

                memberRepository,

                notificationRepository,

                eventPublisher,

                List.of(
                        new ApproachingDeadlineStrategy(),
                        new OverdueDeadlineStrategy()
                )
        );
    }

    private void prepareActiveTask() {

        Project project = mock(Project.class);

        Task task = mock(Task.class);

        User recipient = mock(User.class);

        when(projectRepository.findByIdForUpdate(projectId))
                .thenReturn(Optional.of(project));

        when(taskRepository.findByIdAndProjectId(
                taskId,
                projectId
        )).thenReturn(Optional.of(task));

        when(task.getId()).thenReturn(taskId);

        when(task.getStatus())
                .thenReturn(TaskStatus.TODO);

        when(task.getDueDate())
                .thenReturn(today.plusDays(1));

        when(task.getAssignedUser())
                .thenReturn(recipient);

        when(recipient.getId()).thenReturn(userId);

        when(recipient.isEnabled()).thenReturn(true);

        when(memberRepository.existsByProjectIdAndUserId(
                projectId,
                userId
        )).thenReturn(true);
    }

    @Test
    void shouldCreateReminderAndPublishEvent() {

        // Arrange

        prepareActiveTask();

        when(notificationRepository.insertDeadlineReminder(

                userId,

                taskId,

                "DEADLINE_APPROACHING",

                "Your task is due in 1 day.",

                today.plusDays(1)

        )).thenReturn(1);

        // Act

        reminderService.processTask(
                projectId,
                taskId,
                today
        );

        // Assert

        verify(notificationRepository)
                .insertDeadlineReminder(
                        userId,
                        taskId,
                        "DEADLINE_APPROACHING",
                        "Your task is due in 1 day.",
                        today.plusDays(1)
                );

        verify(eventPublisher).publishEvent(
                new NotificationCreatedEvent(userId)
        );
    }

    @Test
    void shouldNotPublishEventForDuplicateReminder() {

        // Arrange

        prepareActiveTask();

        when(notificationRepository.insertDeadlineReminder(

                userId,

                taskId,

                "DEADLINE_APPROACHING",

                "Your task is due in 1 day.",

                today.plusDays(1)

        )).thenReturn(0);

        // Act

        reminderService.processTask(
                projectId,
                taskId,
                today
        );

        // Assert

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldIgnoreCompletedTask() {

        Project project = mock(Project.class);

        Task task = mock(Task.class);

        User recipient = mock(User.class);

        when(projectRepository.findByIdForUpdate(projectId))
                .thenReturn(Optional.of(project));

        when(taskRepository.findByIdAndProjectId(
                taskId,
                projectId
        )).thenReturn(Optional.of(task));

        when(task.getDueDate())
                .thenReturn(today.minusDays(1));

        when(task.getAssignedUser())
                .thenReturn(recipient);

        when(task.getStatus())
                .thenReturn(TaskStatus.DONE);

        reminderService.processTask(
                projectId,
                taskId,
                today
        );

        verifyNoInteractions(
                notificationRepository,
                eventPublisher
        );
    }
}