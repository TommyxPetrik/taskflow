package com.taskflow.backend.strategy;

import com.taskflow.backend.enums.NotificationType;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class ApproachingDeadlineStrategy
        implements DeadlineReminderStrategy {

    @Override
    public boolean matches(

            LocalDate dueDate,

            LocalDate today

    ) {

        return !dueDate.isBefore(today)

                && !dueDate.isAfter(
                today.plusDays(3)
        );
    }

    @Override
    public NotificationType getType() {

        return NotificationType.DEADLINE_APPROACHING;
    }

    @Override
    public String getMessage(

            LocalDate dueDate,

            LocalDate today

    ) {

        long daysRemaining =
                ChronoUnit.DAYS.between(
                        today,
                        dueDate
                );

        if (daysRemaining == 0) {

            return "Your task is due today.";
        }

        return "Your task is due in "
                + daysRemaining
                + (daysRemaining == 1 ? " day." : " days.");
    }
}