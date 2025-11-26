package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipEntity;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.springframework.stereotype.Repository;
import java.util.List;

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
}
