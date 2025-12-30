package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation.jpa.JpaConversationEntity;
import be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation.jpa.JpaConversationRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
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

    @Override
    public Optional<Conversation> findAiBotFor(UserId userId) {
        return jpaConversationRepository
                .findAiBotConversationFor(userId.id())
                .map(JpaConversationEntity::toDomain);
    }

    @Override
    public List<Conversation> findAllOfUser(UserId userId) {
        return jpaConversationRepository
                .findAllByParticipantUserIdsContainsAndTypeNot(
                        userId.id(),
                        ConversationType.AIBOT,
                        Sort.by(Sort.Direction.DESC, "created")
                )
                .stream()
                .map(JpaConversationEntity::toDomain)
                .toList();
    }

    @Override
    public void delete(Conversation conversation) {
        JpaConversationEntity jpaEntity = JpaConversationEntity.fromDomain(conversation);
        jpaConversationRepository.delete(jpaEntity);
    }

}
