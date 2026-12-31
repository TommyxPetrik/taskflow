package com.taskflow.backend.repository;

import com.taskflow.backend.entity.Comment;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommentRepository
        extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = "author")
    List<Comment> findAllByTaskIdOrderByCreatedAtAscIdAsc(
            Long taskId
    );

    Optional<Comment> findByIdAndTaskId(
            Long id,
            Long taskId
    );
}