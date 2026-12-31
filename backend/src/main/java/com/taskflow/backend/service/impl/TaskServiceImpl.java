package com.taskflow.backend.service.impl;

import com.taskflow.backend.dto.PageResponse;
import com.taskflow.backend.dto.task.*;
import com.taskflow.backend.entity.Project;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.entity.User;
import com.taskflow.backend.enums.*;
import com.taskflow.backend.exception.ResourceNotFoundException;
import com.taskflow.backend.exception.TaskConflictException;
import com.taskflow.backend.mapper.TaskMapper;
import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.repository.UserRepository;
import com.taskflow.backend.security.ProjectPermissionService;
import com.taskflow.backend.service.TaskService;
import com.taskflow.backend.service.TaskWorkflowService;
import java.util.Objects;

import com.taskflow.backend.event.TaskChangedEvent;
import com.taskflow.backend.enums.TaskHistoryAction;
import org.springframework.context.ApplicationEventPublisher;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.taskflow.backend.event.TaskAssignedEvent;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectPermissionService permissionService;
    private final TaskWorkflowService workflowService;
    private final TaskMapper taskMapper;

    private final ApplicationEventPublisher eventPublisher;


    // 1. CREATE TASK

    @Override
    public TaskResponse createTask(
            Long projectId,
            CreateTaskRequest request,
            Long userId
    ) {

        Project project = getLockedProject(projectId);

        requireEditor(projectId, userId);

        User creator = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        Task task = new Task();

        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setType(request.type());
        task.setDueDate(request.dueDate());

        task.setStatus(TaskStatus.BACKLOG);
        task.setProject(project);
        task.setCreatedBy(creator);

        task.setAssignedUser(
                resolveAssignee(
                        projectId,
                        request.assignedUserId()
                )
        );

        if (request.parentTaskId() != null) {

            Task parent = getTaskOrThrow(
                    projectId,
                    request.parentTaskId()
            );

            task.setParentTask(parent);
        }

        Task savedTask = taskRepository.saveAndFlush(task);
        publishAssignment(savedTask, userId);

        eventPublisher.publishEvent(
                new TaskChangedEvent(
                        savedTask.getId(),
                        userId,
                        TaskHistoryAction.CREATED,
                        null,
                        null,
                        savedTask.getTitle()
                )
        );

        return taskMapper.toResponse(savedTask);
    }


    // 2. GET TASK BY ID

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTask(
            Long projectId,
            Long taskId,
            Long userId
    ) {

        permissionService.requireMembership(
                projectId,
                userId
        );

        return taskMapper.toResponse(
                getTaskOrThrow(projectId, taskId)
        );
    }


    // 3. GET FILTERED TASKS

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getTasks(
            Long projectId,
            Long userId,
            String search,
            TaskStatus status,
            TaskPriority priority,
            TaskType type,
            Long assignedUserId,
            Long parentTaskId,
            int page,
            int size,
            String sortBy,
            Sort.Direction direction
    ) {

        permissionService.requireMembership(
                projectId,
                userId
        );

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        String sortingProperty = switch (sortBy) {

            case "title" -> "title";

            case "dueDate" -> "dueDate";

            case "createdAt" -> "createdAt";

            case "updatedAt" -> "updatedAt";

            default -> throw new IllegalArgumentException(
                    "Invalid sorting property"
            );
        };

        Sort sort = Sort.by(direction, sortingProperty)
                .and(Sort.by("id"));

        PageRequest pageable = PageRequest.of(
                page,
                size,
                sort
        );

        return PageResponse.from(

                taskRepository.findFilteredTasks(
                        projectId,
                        search == null ? "" : search.trim(),
                        status,
                        priority,
                        type,
                        assignedUserId,
                        parentTaskId,
                        pageable
                ).map(taskMapper::toResponse)
        );
    }


    // 4. UPDATE TASK

    @Override
    public TaskResponse updateTask(
            Long projectId,
            Long taskId,
            UpdateTaskRequest request,
            Long userId
    ) {

        getLockedProject(projectId);
        requireEditor(projectId, userId);

        Task task = getTaskOrThrow(projectId, taskId);

        validateVersion(task, request.version());

        publishChange(
                task, userId, "title",
                task.getTitle(),
                request.title().trim()
        );

        publishChange(
                task, userId, "priority",
                task.getPriority(),
                request.priority()
        );

        publishChange(
                task, userId, "type",
                task.getType(),
                request.type()
        );

        publishChange(
                task, userId, "dueDate",
                task.getDueDate(),
                request.dueDate()
        );

        publishChange(
                task, userId, "description",
                task.getDescription(),
                request.description()
        );

        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setType(request.type());
        task.setDueDate(request.dueDate());

        return taskMapper.toResponse(
                taskRepository.saveAndFlush(task)
        );
    }


    // 5. UPDATE TASK STATUS

    @Override
    public TaskResponse updateStatus(
            Long projectId,
            Long taskId,
            UpdateTaskStatusRequest request,
            Long userId
    ) {

        getLockedProject(projectId);
        requireEditor(projectId, userId);

        Task task = getTaskOrThrow(projectId, taskId);

        validateVersion(task, request.version());

        workflowService.validateTransition(
                task.getStatus(),
                request.status()
        );

        publishChange(
                task,
                userId,
                "status",
                task.getStatus(),
                request.status()
        );

        task.setStatus(request.status());

        return taskMapper.toResponse(
                taskRepository.saveAndFlush(task)
        );
    }


    // 6. ASSIGN TASK

    // 6. ASSIGN TASK

    @Override
    public TaskResponse assignTask(
            Long projectId,
            Long taskId,
            AssignTaskRequest request,
            Long userId
    ) {

        getLockedProject(projectId);
        requireEditor(projectId, userId);

        Task task = getTaskOrThrow(projectId, taskId);

        validateVersion(task, request.version());

        User newAssignee = resolveAssignee(
                projectId,
                request.assignedUserId()
        );

        Long oldAssigneeId =
                task.getAssignedUser() != null
                        ? task.getAssignedUser().getId()
                        : null;

        Long newAssigneeId =
                newAssignee != null
                        ? newAssignee.getId()
                        : null;

        publishChange(
                task,
                userId,
                "assignee",
                oldAssigneeId,
                newAssigneeId
        );

        Long previousAssigneeId =
                task.getAssignedUser() == null
                        ? null
                        : task.getAssignedUser().getId();

        task.setAssignedUser(newAssignee);

        Task savedTask = taskRepository.saveAndFlush(task);

        if (!Objects.equals(oldAssigneeId, newAssigneeId)) {

            publishAssignment(savedTask, userId);
        }


        return taskMapper.toResponse(savedTask);
    }


    // 7. DELETE TASK

    @Override
    public void deleteTask(
            Long projectId,
            Long taskId,
            Long version,
            Long userId
    ) {

        getLockedProject(projectId);

        permissionService.requireRole(
                projectId,
                userId,
                ProjectRole.OWNER,
                ProjectRole.MANAGER
        );

        Task task = getTaskOrThrow(
                projectId,
                taskId
        );

        validateVersion(task, version);

        if (taskRepository.existsByParentTaskId(taskId)) {

            throw new TaskConflictException(
                    "Remove subtasks before deleting the parent task"
            );
        }

        taskRepository.delete(task);
    }


    // PRIVATE HELPER METHODS

    private Project getLockedProject(Long projectId) {

        return projectRepository
                .findByIdForUpdate(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"
                        )
                );
    }

    private Task getTaskOrThrow(
            Long projectId,
            Long taskId
    ) {

        return taskRepository
                .findByIdAndProjectId(taskId, projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found"
                        )
                );
    }

    private void requireEditor(
            Long projectId,
            Long userId
    ) {

        permissionService.requireRole(
                projectId,
                userId,
                ProjectRole.OWNER,
                ProjectRole.MANAGER,
                ProjectRole.DEVELOPER
        );
    }

    private User resolveAssignee(
            Long projectId,
            Long assignedUserId
    ) {

        if (assignedUserId == null) {
            return null;
        }

        if (!permissionService
                .requireMembership(projectId, assignedUserId)
                .getUser().isEnabled()) {

            throw new IllegalArgumentException(
                    "Assigned user is not active"
            );
        }

        return userRepository.findById(assignedUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Assigned user not found"
                        )
                );
    }

    private void validateVersion(
            Task task,
            Long requestedVersion
    ) {

        if (!Objects.equals(
                task.getVersion(),
                requestedVersion
        )) {

            throw new TaskConflictException(
                    "Task has been modified. Reload it and try again."
            );
        }
    }
    private void publishChange(
            Task task,
            Long userId,
            String fieldName,
            Object oldValue,
            Object newValue
    ) {

        if (Objects.equals(oldValue, newValue)) {
            return;
        }

        eventPublisher.publishEvent(
                new TaskChangedEvent(

                        task.getId(),
                        userId,
                        TaskHistoryAction.FIELD_CHANGED,
                        fieldName,

                        oldValue != null
                                ? oldValue.toString()
                                : null,

                        newValue != null
                                ? newValue.toString()
                                : null
                )
        );
    }
    private void publishAssignment(
            Task task,
            Long userId
    ) {

        if (task.getAssignedUser() == null) {
            return;
        }

        eventPublisher.publishEvent(
                new TaskAssignedEvent(
                        task.getId(),
                        task.getAssignedUser().getId(),
                        userId
                )
        );
    }
}