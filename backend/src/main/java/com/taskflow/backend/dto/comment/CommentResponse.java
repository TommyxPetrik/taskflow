package com.taskflow.backend.dto.comment;

import java.time.Instant;

public record CommentResponse(

        Long id,
        Long taskId,
        Long authorId,
        String authorUsername,
        String authorFirstName,
        String authorLastName,
        String content,
        Instant createdAt,
        Instant updatedAt

) {}