package com.taskflow.backend.security;

import com.taskflow.backend.entity.User;
import com.taskflow.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor
        implements ChannelInterceptor {

    private final JwtService jwtService;

    private final UserRepository userRepository;

    private static final String NOTIFICATION_DESTINATION =
            "/user/queue/notifications";

    private final Map<String, String> sessionTokens =
            new ConcurrentHashMap<>();

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel
    ) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class
                );

        if (accessor == null) {
            return null;
        }

        StompCommand command = accessor.getCommand();

        if (command == null &&
                accessor.getMessageType() ==
                        SimpMessageType.HEARTBEAT) {
            return message;
        }

        if (StompCommand.CONNECT.equals(command) ||
                StompCommand.STOMP.equals(command)) {

            String authorization =
                    accessor.getFirstNativeHeader(
                            "Authorization"
                    );

            if (authorization == null ||
                    !authorization.startsWith("Bearer ")) {

                throw new AccessDeniedException(
                        "Missing JWT token"
                );
            }

            String token = authorization.substring(7);

            Long userId = validateToken(token);

            String sessionId = accessor.getSessionId();

            if (sessionId == null ||
                    sessionTokens.putIfAbsent(
                            sessionId, token
                    ) != null) {

                throw new AccessDeniedException(
                        "Invalid session"
                );
            }

            accessor.setUser(() -> userId.toString());

            accessor.removeNativeHeader("Authorization");

            return message;
        }

        if (StompCommand.DISCONNECT.equals(command)) {
            return message;
        }

        String sessionId = accessor.getSessionId();

        String token = sessionId == null
                ? null
                : sessionTokens.get(sessionId);

        if (token == null) {

            throw new AccessDeniedException(
                    "Unauthenticated connection"
            );
        }

        Long userId = validateToken(token);

        if (accessor.getUser() == null ||
                !userId.toString().equals(
                        accessor.getUser().getName()
                )) {

            throw new AccessDeniedException(
                    "Invalid session identity"
            );
        }

        if (StompCommand.SUBSCRIBE.equals(command)) {

            if (!NOTIFICATION_DESTINATION.equals(
                    accessor.getDestination()
            )) {

                throw new AccessDeniedException(
                        "Subscription not allowed"
                );
            }

            return message;
        }

        if (StompCommand.UNSUBSCRIBE.equals(command)) {
            return message;
        }

        throw new AccessDeniedException(
                "Command not allowed"
        );
    }

    private Long validateToken(String token) {

        Long userId;

        try {

            userId = jwtService.extractUserId(token);

        } catch (RuntimeException exception) {

            throw new AccessDeniedException(
                    "Invalid or expired token"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "User not found"
                        )
                );

        if (!user.isEnabled()) {

            throw new AccessDeniedException(
                    "User is disabled"
            );
        }

        return userId;
    }

    public Message<?> checkOutbound(
            Message<?> message
    ) {

        if (SimpMessageHeaderAccessor.getMessageType(
                message.getHeaders()
        ) != SimpMessageType.MESSAGE) {

            return message;
        }

        String sessionId =
                SimpMessageHeaderAccessor.getSessionId(
                        message.getHeaders()
                );

        String token = sessionId == null
                ? null
                : sessionTokens.get(sessionId);

        if (token == null) {
            return null;
        }

        try {

            validateToken(token);

            return message;

        } catch (RuntimeException exception) {

            return null;
        }
    }

    @EventListener
    public void handleDisconnect(
            SessionDisconnectEvent event
    ) {

        sessionTokens.remove(event.getSessionId());
    }
}