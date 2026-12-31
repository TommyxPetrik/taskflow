package com.taskflow.backend.event;

import com.taskflow.backend.service.NotificationWorker;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationWorker notificationWorker;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleTaskAssigned(
            TaskAssignedEvent event
    ) {

        notificationWorker
                .createAssignmentNotification(event);
    }
}