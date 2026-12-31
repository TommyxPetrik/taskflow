package com.taskflow.backend.service;

import com.taskflow.backend.dto.PageResponse;
import com.taskflow.backend.dto.task.*;
import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.enums.TaskPriority;
import com.taskflow.backend.enums.TaskType;

import org.springframework.data.domain.Sort;

public interface TaskService {

    TaskResponse createTask(
            Long projectId,
            CreateTaskRequest request,
            Long userId
    );

    TaskResponse getTask(
            Long projectId,
            Long taskId,
            Long userId
    );

    PageResponse<TaskResponse> getTasks(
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
    );

    TaskResponse updateTask(
            Long projectId,
            Long taskId,
            UpdateTaskRequest request,
            Long userId
    );

    TaskResponse updateStatus(
            Long projectId,
            Long taskId,
            UpdateTaskStatusRequest request,
            Long userId
    );

    TaskResponse assignTask(
            Long projectId,
            Long taskId,
            AssignTaskRequest request,
            Long userId
    );

    void deleteTask(
            Long projectId,
            Long taskId,
            Long version,
            Long userId
    );
}