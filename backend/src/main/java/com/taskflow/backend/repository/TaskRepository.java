package com.taskflow.backend.repository;

import com.taskflow.backend.entity.Task;
import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.enums.TaskPriority;
import com.taskflow.backend.enums.TaskType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaskRepository
        extends JpaRepository<Task, Long> {

    Optional<Task> findByIdAndProjectId(
            Long id,
            Long projectId
    );

    boolean existsByParentTaskId(Long parentTaskId);

    boolean existsByProjectIdAndAssignedUserId(
            Long projectId,
            Long assignedUserId
    );

    @EntityGraph(attributePaths = {
            "assignedUser",
            "createdBy",
            "parentTask"
    })
    @Query("""
        SELECT t FROM Task t
        LEFT JOIN t.assignedUser a
        LEFT JOIN t.parentTask p
        WHERE t.project.id = :projectId
        AND LOWER(t.title)
            LIKE LOWER(CONCAT('%', :search, '%'))
        AND (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        AND (:type IS NULL OR t.type = :type)
        AND (:assignedUserId IS NULL OR a.id = :assignedUserId)
        AND (:parentTaskId IS NULL OR p.id = :parentTaskId)
        """)
    Page<Task> findFilteredTasks(
            @Param("projectId") Long projectId,
            @Param("search") String search,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("type") TaskType type,
            @Param("assignedUserId") Long assignedUserId,
            @Param("parentTaskId") Long parentTaskId,
            Pageable pageable
    );
}