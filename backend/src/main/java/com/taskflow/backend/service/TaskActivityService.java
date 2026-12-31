package com.taskflow.backend.service;

import com.taskflow.backend.dto.comment.*;
import com.taskflow.backend.dto.history.TaskHistoryResponse;

import java.util.List;

public interface TaskActivityService {

    List<CommentResponse> getComments(
            Long projectId,
            Long taskId,
            Long userId
    );

    CommentResponse addComment(
            Long projectId,
            Long taskId,
            CommentRequest request,
            Long userId
    );

    CommentResponse updateComment(
            Long projectId,
            Long taskId,
            Long commentId,
            CommentRequest request,
            Long userId
    );

    void deleteComment(
            Long projectId,
            Long taskId,
            Long commentId,
            Long userId
    );

    List<TaskHistoryResponse> getHistory(
            Long projectId,
            Long taskId,
            Long userId
    );
}