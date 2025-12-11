package be.kdg.ipj3.platform.backend.communication.internalapi;

import java.util.List;
import java.util.UUID;

public interface ConversationApi {
    ConversationView createGroupConversation(List<UUID> participantIds);
}
