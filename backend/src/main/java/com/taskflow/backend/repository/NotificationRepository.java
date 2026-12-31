package com.taskflow.backend.repository;

import com.taskflow.backend.entity.Notification;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    @EntityGraph(attributePaths = {"task", "task.project"})
    List<Notification> findTop20ByRecipientIdOrderByCreatedAtDescIdDesc(
            Long recipientId
    );

    long countByRecipientIdAndReadFalse(
            Long recipientId
    );

    Optional<Notification> findByIdAndRecipientId(
            Long id,
            Long recipientId
    );
    @Modifying
    @Query(
            value = """
                INSERT INTO notifications (
                    recipient_id,
                    task_id,
                    type,
                    message,
                    is_read,
                    reminder_due_date,
                    created_at,
                    updated_at
                )
                VALUES (
                    :recipientId,
                    :taskId,
                    :type,
                    :message,
                    FALSE,
                    :dueDate,
                    NOW(),
                    NOW()
                )
                ON CONFLICT (
                    recipient_id,
                    task_id,
                    type,
                    reminder_due_date
                )
                WHERE reminder_due_date IS NOT NULL
                DO NOTHING
                """,
            nativeQuery = true
    )
    int insertDeadlineReminder(

            @Param("recipientId")
            Long recipientId,

            @Param("taskId")
            Long taskId,

            @Param("type")
            String type,

            @Param("message")
            String message,

            @Param("dueDate")
            LocalDate dueDate
    );
}