package com.taskflow.backend.controller;

import com.taskflow.backend.dto.comment.*;
import com.taskflow.backend.dto.history.TaskHistoryResponse;
import com.taskflow.backend.security.CustomUserDetails;
import com.taskflow.backend.service.TaskActivityService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
        name = "task activity controller",
        description = "Project and task statistics"
)
@RestController
@RequestMapping("/api/projects/{projectId}/tasks/{taskId}")
@RequiredArgsConstructor
public class TaskActivityController {

    private final TaskActivityService activityService;


    @GetMapping("/comments")
    public List<CommentResponse> getComments(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return activityService.getComments(
                projectId, taskId, user.getId()
        );
    }


    @PostMapping("/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(activityService.addComment(
                        projectId,
                        taskId,
                        request,
                        user.getId()
                ));
    }


    @PutMapping("/comments/{commentId}")
    public CommentResponse updateComment(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return activityService.updateComment(
                projectId,
                taskId,
                commentId,
                request,
                user.getId()
        );
    }


    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @PathVariable Long commentId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        activityService.deleteComment(
                projectId,
                taskId,
                commentId,
                user.getId()
        );

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/history")
    public List<TaskHistoryResponse> getHistory(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        return activityService.getHistory(
                projectId,
                taskId,
                user.getId()
        );
    }
}