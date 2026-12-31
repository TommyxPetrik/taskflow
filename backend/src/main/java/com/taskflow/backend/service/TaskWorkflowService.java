package com.taskflow.backend.service;

import com.taskflow.backend.enums.TaskStatus;
import com.taskflow.backend.exception.InvalidTaskStatusException;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class TaskWorkflowService {

    private static final Map<TaskStatus, Set<TaskStatus>>
            ALLOWED_TRANSITIONS = Map.of(

            TaskStatus.BACKLOG,
            Set.of(
                    TaskStatus.TODO,
                    TaskStatus.CANCELLED
            ),

            TaskStatus.TODO,
            Set.of(
                    TaskStatus.IN_PROGRESS,
                    TaskStatus.BACKLOG,
                    TaskStatus.CANCELLED
            ),

            TaskStatus.IN_PROGRESS,
            Set.of(
                    TaskStatus.IN_REVIEW,
                    TaskStatus.TODO,
                    TaskStatus.CANCELLED
            ),

            TaskStatus.IN_REVIEW,
            Set.of(
                    TaskStatus.DONE,
                    TaskStatus.IN_PROGRESS
            ),

            TaskStatus.DONE,
            Set.of(TaskStatus.TODO),

            TaskStatus.CANCELLED,
            Set.of(TaskStatus.BACKLOG)
    );

    public boolean isTransitionAllowed(
            TaskStatus current,
            TaskStatus next
    ) {

        return current == next ||
                ALLOWED_TRANSITIONS
                        .getOrDefault(current, Set.of())
                        .contains(next);
    }

    public void validateTransition(
            TaskStatus current,
            TaskStatus next
    ) {

        if (!isTransitionAllowed(current, next)) {

            throw new InvalidTaskStatusException(
                    "Cannot change task status from "
                            + current + " to " + next
            );
        }
    }
}