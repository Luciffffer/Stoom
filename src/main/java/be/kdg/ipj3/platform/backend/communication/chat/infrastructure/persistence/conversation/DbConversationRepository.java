package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation.jpa.JpaConversationEntity;
import be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation.jpa.JpaConversationRepository;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbConversationRepository implements ConversationRepository {

    private final JpaConversationRepository jpaConversationRepository;


    public DbConversationRepository(JpaConversationRepository jpaConversationRepository) {
        this.jpaConversationRepository = jpaConversationRepository;
    }

    @Override
    public void save(Conversation conversation) {
        JpaConversationEntity jpaEntity = JpaConversationEntity.fromDomain(conversation);
        jpaConversationRepository.save(jpaEntity);
    }

    @Override
    public Optional<Conversation> findById(ConversationId id) {
        return jpaConversationRepository.findById(id.id())
                .map(JpaConversationEntity::toDomain);
    }

    @Override
    public Optional<Conversation> findDirectBetween(UserId userA, UserId userB) {
        return jpaConversationRepository
                .findDirectConversationBetween(userA.id(), userB.id())
                .map(JpaConversationEntity::toDomain);
    }

}
