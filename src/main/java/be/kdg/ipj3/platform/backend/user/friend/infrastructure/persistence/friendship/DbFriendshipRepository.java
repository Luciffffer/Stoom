package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipEntity;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class DbFriendshipRepository implements FriendshipRepository {

    private final JpaFriendshipRepository jpaFriendshipRepository;

    public DbFriendshipRepository(JpaFriendshipRepository jpaFriendshipRepository) {
        this.jpaFriendshipRepository = jpaFriendshipRepository;
    }

    @Override
    public void save(Friendship friendship) {
        JpaFriendshipEntity jpaFriendshipEntity = JpaFriendshipEntity.fromDomain(friendship);
        this.jpaFriendshipRepository.save(jpaFriendshipEntity);
    }

    @Override
    public List<Friendship> findAllByUserId(UserId userId) {
        // Pass same userId for both A and B
        return this.jpaFriendshipRepository.findAllByUserAIdOrUserBId(userId.id(), userId.id())
                .stream().map(JpaFriendshipEntity::toDomain).toList();
    }

    @Override
    public Optional<Friendship> findByUserIds(UserId userId1, UserId userId2) {

        // always store smallest UUID first
        UserId first = userId1.id().compareTo(userId2.id()) < 0 ? userId1 : userId2;
        UserId second = userId1.id().compareTo(userId2.id()) < 0 ? userId2 : userId1;

        return this.jpaFriendshipRepository.findByUserAIdAndUserBId(first.id(),second.id())
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public Optional<Friendship> findById(FriendshipId id) {
        return jpaFriendshipRepository.findById(id.id())
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public Optional<Friendship> findFriendshipBetweenUsers(UserId userA, UserId userB) {
        return jpaFriendshipRepository.findFriendshipBetweenUsers(userA.id(), userB.id())
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public void delete(Friendship friendship) {
        jpaFriendshipRepository.deleteById(friendship.getId().id());
    }
}
