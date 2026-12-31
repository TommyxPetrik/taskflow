package com.taskflow.backend.repository;

import com.taskflow.backend.entity.Task;
import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.enums.TaskPriority;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DashboardRepository
        extends Repository<Task, Long> {

    // Projections

    interface StatusCount {

        TaskStatus getStatus();

        Long getTotal();
    }

    interface PriorityCount {

        TaskPriority getPriority();

        Long getTotal();
    }

    interface ProjectStats {

        Long getProjectId();

        String getProjectName();

        Long getTotalTasks();

        Long getCompletedTasks();
    }

    // Tasks grouped by status

    @Query("""
            SELECT t.status AS status,
                   COUNT(t.id) AS total
            FROM Task t
            WHERE EXISTS (
                SELECT pm.id
                FROM ProjectMember pm
                WHERE pm.project = t.project
                  AND pm.user.id = :userId
            )
            GROUP BY t.status
            """)
    List<StatusCount> countTasksByStatus(
            @Param("userId") Long userId
    );

    // Tasks grouped by priority

    @Query("""
            SELECT t.priority AS priority,
                   COUNT(t.id) AS total
            FROM Task t
            WHERE EXISTS (
                SELECT pm.id
                FROM ProjectMember pm
                WHERE pm.project = t.project
                  AND pm.user.id = :userId
            )
            GROUP BY t.priority
            """)
    List<PriorityCount> countTasksByPriority(
            @Param("userId") Long userId
    );

    // Overdue tasks

    @Query("""
            SELECT COUNT(t.id)
            FROM Task t
            WHERE EXISTS (
                SELECT pm.id
                FROM ProjectMember pm
                WHERE pm.project = t.project
                  AND pm.user.id = :userId
            )
            AND t.dueDate < :today
            AND t.status <> :doneStatus
            AND t.status <> :cancelledStatus
            """)
    long countOverdueTasks(

            @Param("userId") Long userId,

            @Param("today") LocalDate today,

            @Param("doneStatus") TaskStatus doneStatus,

            @Param("cancelledStatus") TaskStatus cancelledStatus
    );

    // Project progress

    @Query("""
            SELECT p.id AS projectId,
                   p.name AS projectName,
                   COUNT(t.id) AS totalTasks,
                   SUM(
                       CASE
                           WHEN t.status = :doneStatus
                           THEN 1
                           ELSE 0
                       END
                   ) AS completedTasks
            FROM ProjectMember pm
            JOIN pm.project p
            LEFT JOIN Task t ON t.project = p
            WHERE pm.user.id = :userId
            GROUP BY p.id, p.name
            ORDER BY p.name, p.id
            """)
    List<ProjectStats> findProjectStats(

            @Param("userId") Long userId,

            @Param("doneStatus") TaskStatus doneStatus
    );
}