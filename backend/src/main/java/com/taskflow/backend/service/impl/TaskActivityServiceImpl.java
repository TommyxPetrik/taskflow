package com.taskflow.backend.service.impl;

import com.taskflow.backend.dto.comment.*;
import com.taskflow.backend.dto.history.TaskHistoryResponse;
import com.taskflow.backend.entity.*;
import com.taskflow.backend.enums.ProjectRole;

import com.taskflow.backend.exception.ResourceNotFoundException;
import com.taskflow.backend.repository.*;
import com.taskflow.backend.security.ProjectPermissionService;
import com.taskflow.backend.service.TaskActivityService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskActivityServiceImpl
        implements TaskActivityService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final TaskHistoryRepository historyRepository;
    private final ProjectPermissionService permissionService;


    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(
            Long projectId,
            Long taskId,
            Long userId
    ) {

        permissionService.requireMembership(
                projectId,
                userId
        );

        getTask(projectId, taskId);

        return commentRepository
                .findAllByTaskIdOrderByCreatedAtAscIdAsc(taskId)
                .stream()
                .map(this::toCommentResponse)
                .toList();
    }


    @Override
    public CommentResponse addComment(
            Long projectId,
            Long taskId,
            CommentRequest request,
            Long userId
    ) {

        requireEditor(projectId, userId);

        Task task = getTask(projectId, taskId);

        User author = userRepository
                .getReferenceById(userId);

        Comment comment = new Comment();

        comment.setTask(task);
        comment.setAuthor(author);
        comment.setContent(request.content().trim());

        return toCommentResponse(
                commentRepository.saveAndFlush(comment)
        );
    }


    @Override
    public CommentResponse updateComment(
            Long projectId,
            Long taskId,
            Long commentId,
            CommentRequest request,
            Long userId
    ) {

        requireEditor(projectId, userId);

        getTask(projectId, taskId);

        Comment comment = getComment(
                commentId,
                taskId
        );

        validateAuthor(comment, userId);

        comment.setContent(request.content().trim());

        return toCommentResponse(
                commentRepository.saveAndFlush(comment)
        );
    }


    @Override
    public void deleteComment(
            Long projectId,
            Long taskId,
            Long commentId,
            Long userId
    ) {

        requireEditor(projectId, userId);

        getTask(projectId, taskId);

        Comment comment = getComment(
                commentId,
                taskId
        );

        validateAuthor(comment, userId);

        commentRepository.delete(comment);
    }


    @Override
    @Transactional(readOnly = true)
    public List<TaskHistoryResponse> getHistory(
            Long projectId,
            Long taskId,
            Long userId
    ) {

        permissionService.requireMembership(
                projectId,
                userId
        );

        getTask(projectId, taskId);

        return historyRepository
                .findAllByTaskIdOrderByCreatedAtDescIdDesc(taskId)
                .stream()
                .map(this::toHistoryResponse)
                .toList();
    }


    // PRIVATE HELPER METHODS

    private Task getTask(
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

    private Comment getComment(
            Long commentId,
            Long taskId
    ) {

        return commentRepository
                .findByIdAndTaskId(commentId, taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Comment not found"
                        )
                );
    }

    private void requireEditor(
            Long projectId,
            Long userId
    ) {

        projectRepository.findByIdForUpdate(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"
                        )
                );

        permissionService.requireRole(
                projectId,
                userId,
                ProjectRole.OWNER,
                ProjectRole.MANAGER,
                ProjectRole.DEVELOPER
        );
    }

    private void validateAuthor(
            Comment comment,
            Long userId
    ) {

        if (!Objects.equals(
                comment.getAuthor().getId(),
                userId
        )) {

            throw new AccessDeniedException(
                    "You can only modify your own comments"
            );
        }
    }

    private CommentResponse toCommentResponse(
            Comment comment
    ) {

        User author = comment.getAuthor();

        return new CommentResponse(

                comment.getId(),
                comment.getTask().getId(),
                author.getId(),
                author.getUsername(),
                author.getFirstName(),
                author.getLastName(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }

    private TaskHistoryResponse toHistoryResponse(
            TaskHistory history
    ) {

        return new TaskHistoryResponse(

                history.getId(),
                history.getTask().getId(),
                history.getChangedBy().getId(),
                history.getChangedBy().getUsername(),
                history.getAction(),
                history.getFieldName(),
                history.getOldValue(),
                history.getNewValue(),
                history.getCreatedAt()
        );
    }
}