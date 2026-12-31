package com.taskflow.backend.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationWebSocketListener {

    private final SimpMessagingTemplate messagingTemplate;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleNotificationCreated(
            NotificationCreatedEvent event
    ) {

        try {

            messagingTemplate.convertAndSendToUser(

                    event.recipientId().toString(),

                    "/queue/notifications",

                    "NOTIFICATIONS_UPDATED"
            );

            log.info(
                    "WebSocket update sent for user {}",
                    event.recipientId()
            );

        } catch (RuntimeException exception) {

            log.warn(
                    "Could not send WebSocket update for user {}",
                    event.recipientId(),
                    exception
            );
        }
    }
}