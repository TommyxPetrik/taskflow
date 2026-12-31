package com.taskflow.backend.service.impl;

import com.taskflow.backend.dto.task.TaskResponse;
import com.taskflow.backend.dto.task.UpdateTaskStatusRequest;

import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.Task;

import com.taskflow.backend.enums.ProjectRole;
import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.enums.TaskHistoryAction;

import com.taskflow.backend.event.TaskChangedEvent;

import com.taskflow.backend.exception.TaskConflictException;

import com.taskflow.backend.mapper.TaskMapper;

import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.repository.UserRepository;

import com.taskflow.backend.security.ProjectPermissionService;

import com.taskflow.backend.service.TaskWorkflowService;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectPermissionService permissionService;

    @Mock
    private TaskWorkflowService workflowService;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TaskServiceImpl taskService;

    private static final Long PROJECT_ID = 1L;

    private static final Long TASK_ID = 10L;

    private static final Long USER_ID = 2L;

    @Test
    void shouldUpdateTaskStatusSuccessfully() {

        // Arrange

        Project project = mock(Project.class);

        Task task = mock(Task.class);

        UpdateTaskStatusRequest request =
                mock(UpdateTaskStatusRequest.class);

        TaskResponse response =
                mock(TaskResponse.class);

        when(projectRepository.findByIdForUpdate(PROJECT_ID))
                .thenReturn(Optional.of(project));

        when(taskRepository.findByIdAndProjectId(
                TASK_ID,
                PROJECT_ID
        )).thenReturn(Optional.of(task));

        when(task.getId()).thenReturn(TASK_ID);

        when(task.getVersion()).thenReturn(1L);

        when(task.getStatus())
                .thenReturn(TaskStatus.TODO);

        when(request.version()).thenReturn(1L);

        when(request.status())
                .thenReturn(TaskStatus.IN_PROGRESS);

        when(taskRepository.saveAndFlush(task))
                .thenReturn(task);

        when(taskMapper.toResponse(task))
                .thenReturn(response);

        // Act

        TaskResponse result = taskService.updateStatus(
                PROJECT_ID,
                TASK_ID,
                request,
                USER_ID
        );

        // Assert

        assertSame(response, result);

        verify(workflowService).validateTransition(
                TaskStatus.TODO,
                TaskStatus.IN_PROGRESS
        );

        verify(task).setStatus(
                TaskStatus.IN_PROGRESS
        );

        verify(taskRepository).saveAndFlush(task);

        verify(eventPublisher).publishEvent(
                new TaskChangedEvent(
                        TASK_ID,
                        USER_ID,
                        TaskHistoryAction.FIELD_CHANGED,
                        "status",
                        "TODO",
                        "IN_PROGRESS"
                )
        );
    }

    @Test
    void shouldRejectOutdatedTaskVersion() {

        // Arrange

        Project project = mock(Project.class);

        Task task = mock(Task.class);

        UpdateTaskStatusRequest request =
                mock(UpdateTaskStatusRequest.class);

        when(projectRepository.findByIdForUpdate(PROJECT_ID))
                .thenReturn(Optional.of(project));

        when(taskRepository.findByIdAndProjectId(
                TASK_ID,
                PROJECT_ID
        )).thenReturn(Optional.of(task));

        when(task.getVersion()).thenReturn(2L);

        when(request.version()).thenReturn(1L);

        // Act + Assert

        assertThrows(
                TaskConflictException.class,

                () -> taskService.updateStatus(
                        PROJECT_ID,
                        TASK_ID,
                        request,
                        USER_ID
                )
        );

        verify(taskRepository, never())
                .saveAndFlush(any(Task.class));

        verifyNoInteractions(
                workflowService,
                eventPublisher
        );
    }

    @Test
    void shouldRejectUserWithoutEditorPermission() {

        // Arrange

        Project project = mock(Project.class);

        UpdateTaskStatusRequest request =
                mock(UpdateTaskStatusRequest.class);

        when(projectRepository.findByIdForUpdate(PROJECT_ID))
                .thenReturn(Optional.of(project));

        doThrow(new AccessDeniedException("Access denied"))

                .when(permissionService)

                .requireRole(

                        PROJECT_ID,

                        USER_ID,

                        ProjectRole.OWNER,

                        ProjectRole.MANAGER,

                        ProjectRole.DEVELOPER
                );

        // Act + Assert

        assertThrows(

                AccessDeniedException.class,

                () -> taskService.updateStatus(
                        PROJECT_ID,
                        TASK_ID,
                        request,
                        USER_ID
                )
        );

        verifyNoInteractions(
                taskRepository,
                eventPublisher
        );
    }
}