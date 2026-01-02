package be.kdg.ipj3.platform.backend.common.infrastructure.websockets;

import java.util.UUID;

public final class WebSocketTopics {

    // Lobby topics
    private static final String LOBBY_PREFIX = "/topic/lobby.";

    public static String lobby(UUID lobbyId) {
        return LOBBY_PREFIX + lobbyId;
    }

    // Conversation topics
    private static final String CONVERSATION_PREFIX = "/topic/conversation.";

    public static String conversation(UUID conversationId) {
        return CONVERSATION_PREFIX + conversationId;
    }

    // User notification topics
    private static final String USER_NOTIFICATION_PREFIX = "/topic/user.";
    private static final String USER_NOTIFICATION_SUFFIX = ".notifications";

    public static String userNotifications(UUID userId) {
        return USER_NOTIFICATION_PREFIX + userId + USER_NOTIFICATION_SUFFIX;
    }
}
