package com.taskflow.backend.strategy;

import com.taskflow.backend.enums.NotificationType;

import java.time.LocalDate;

public interface DeadlineReminderStrategy {

    boolean matches(
            LocalDate dueDate,
            LocalDate today
    );

    NotificationType getType();

    String getMessage(
            LocalDate dueDate,
            LocalDate today
    );
}