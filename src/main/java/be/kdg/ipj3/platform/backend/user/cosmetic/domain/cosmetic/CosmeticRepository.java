package be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;

import java.util.List;
import java.util.Optional;

public interface CosmeticRepository {
    void save(Cosmetic cosmetic);
    Optional<Cosmetic> findById(CosmeticId id);
    List<Cosmetic> findAll();
    List<Cosmetic> findAllByCosmeticType(CosmeticType cosmeticType);
}