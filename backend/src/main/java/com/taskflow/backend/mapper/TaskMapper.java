package com.taskflow.backend.mapper;

import com.taskflow.backend.dto.task.TaskResponse;
import com.taskflow.backend.entity.Task;
import com.taskflow.backend.entity.User;

import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskResponse toResponse(Task task) {

        User assignedUser = task.getAssignedUser();

        return new TaskResponse(

                task.getId(),
                task.getProject().getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getType(),
                task.getDueDate(),

                task.getCreatedBy().getId(),

                assignedUser != null
                        ? assignedUser.getId()
                        : null,

                assignedUser != null
                        ? assignedUser.getUsername()
                        : null,

                task.getParentTask() != null
                        ? task.getParentTask().getId()
                        : null,

                task.getVersion(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}