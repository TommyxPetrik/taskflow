package com.taskflow.backend.repository;

import com.taskflow.backend.entity.Task;
import com.taskflow.backend.enums.TaskStatus;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface DeadlineReminderRepository
        extends Repository<Task, Long> {

    interface ReminderCandidate {

        Long getTaskId();

        Long getProjectId();
    }

    @Transactional(readOnly = true)
    @Query("""
            SELECT t.id AS taskId,
                   t.project.id AS projectId
            FROM Task t
            WHERE t.dueDate <= :cutoff
              AND t.assignedUser IS NOT NULL
              AND t.status <> :doneStatus
              AND t.status <> :cancelledStatus
            ORDER BY t.id
            """)
    List<ReminderCandidate> findCandidates(

            @Param("cutoff")
            LocalDate cutoff,

            @Param("doneStatus")
            TaskStatus doneStatus,

            @Param("cancelledStatus")
            TaskStatus cancelledStatus
    );
}