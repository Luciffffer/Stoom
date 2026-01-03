package be.kdg.ipj3.platform.backend.communication.api;

import be.kdg.ipj3.platform.backend.game.api.GameId;

import java.util.List;
import java.util.UUID;

public interface ConversationApi {
    ConversationId createGroupConversation(List<UUID> participantIds, GameId gameId);
}
