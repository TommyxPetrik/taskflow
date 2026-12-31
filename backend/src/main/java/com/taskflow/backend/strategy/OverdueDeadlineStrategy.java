package com.taskflow.backend.strategy;

import com.taskflow.backend.enums.NotificationType;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class OverdueDeadlineStrategy
        implements DeadlineReminderStrategy {

    @Override
    public boolean matches(

            LocalDate dueDate,

            LocalDate today

    ) {

        return dueDate.isBefore(today);
    }

    @Override
    public NotificationType getType() {

        return NotificationType.DEADLINE_OVERDUE;
    }

    @Override
    public String getMessage(

            LocalDate dueDate,

            LocalDate today

    ) {

        return "Your task is past its deadline ("
                + dueDate
                + ").";
    }
}