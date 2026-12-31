package com.taskflow.backend.controller;

import com.taskflow.backend.dto.PageResponse;
import com.taskflow.backend.dto.task.*;
import com.taskflow.backend.enums.*;
import com.taskflow.backend.security.CustomUserDetails;
import com.taskflow.backend.service.TaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Tasks",
        description = "Task management and workflow operations"
)
@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "Create task")
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(taskService.createTask(
                        projectId,
                        request,
                        user.getId()
                ));
    }

    @Operation(summary = "Get project tasks")
    @GetMapping("/{taskId}")
    public TaskResponse getTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return taskService.getTask(
                projectId,
                taskId,
                user.getId()
        );
    }

    @Operation(summary = "Get task details")
    @GetMapping
    public PageResponse<TaskResponse> getTasks(

            @PathVariable Long projectId,

            @RequestParam(defaultValue = "") String search,

            @RequestParam(required = false) TaskStatus status,

            @RequestParam(required = false) TaskPriority priority,

            @RequestParam(required = false) TaskType type,

            @RequestParam(required = false) Long assignedUserId,

            @RequestParam(required = false) Long parentTaskId,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "20") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "DESC") Sort.Direction direction,

            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return taskService.getTasks(
                projectId,
                user.getId(),
                search,
                status,
                priority,
                type,
                assignedUserId,
                parentTaskId,
                page,
                size,
                sortBy,
                direction
        );
    }

    @Operation(summary = "Update task")
    @PutMapping("/{taskId}")
    public TaskResponse updateTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return taskService.updateTask(
                projectId,
                taskId,
                request,
                user.getId()
        );
    }

    @Operation(
            summary = "Change task status",
            description = "Changes task status according to the task workflow rules"
    )
    @PatchMapping("/{taskId}/status")
    public TaskResponse updateStatus(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskStatusRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return taskService.updateStatus(
                projectId,
                taskId,
                request,
                user.getId()
        );
    }

    @Operation(summary = "Assign task to project member")
    @PatchMapping("/{taskId}/assignee")
    public TaskResponse assignTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody AssignTaskRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return taskService.assignTask(
                projectId,
                taskId,
                request,
                user.getId()
        );
    }

    @Operation(summary = "Delete task")
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @RequestParam Long version,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        taskService.deleteTask(
                projectId,
                taskId,
                version,
                user.getId()
        );

        return ResponseEntity.noContent().build();
    }
}