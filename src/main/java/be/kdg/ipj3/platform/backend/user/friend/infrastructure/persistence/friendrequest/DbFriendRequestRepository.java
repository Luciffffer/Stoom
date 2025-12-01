package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestRepository;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest.jpa.JpaFriendRequestEntity;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest.jpa.JpaFriendRequestRepository;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipEntity;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbFriendRequestRepository implements FriendRequestRepository {

    private final JpaFriendRequestRepository jpaFriendRequestRepository;

    public DbFriendRequestRepository(JpaFriendRequestRepository jpaFriendRequestRepository) {
        this.jpaFriendRequestRepository = jpaFriendRequestRepository;
    }

    @Override
    public void save(FriendRequest request) {
        JpaFriendRequestEntity jpaFriendRequestEntity = JpaFriendRequestEntity.fromDomain(request);
        this.jpaFriendRequestRepository.save(jpaFriendRequestEntity);
    }

    @Override
    public List<FriendRequest> findAllByReceiverIdAndStatus(UserId receiverId, FriendRequestStatus status) {
        return this.jpaFriendRequestRepository.findByReceiverUserIdAndStatus(receiverId.id(), status)
                .stream().map(JpaFriendRequestEntity::toDomain).toList();
    }

    @Override
    public List<FriendRequest> findAllBySenderIdAndStatus(UserId senderId, FriendRequestStatus status) {
        return this.jpaFriendRequestRepository.findBySenderUserIdAndStatus(senderId.id(), status)
                .stream().map(JpaFriendRequestEntity::toDomain).toList();
    }

    @Override
    public Optional<FriendRequest> findById(FriendRequestId id) {
        return jpaFriendRequestRepository.findById(id.id())
                .map(JpaFriendRequestEntity::toDomain);
    }

    @Override
    public Optional<FriendRequest> findByReceiverIdAndSenderId (UserId senderId, UserId receiverId) {
        return this.jpaFriendRequestRepository.findByReceiverUserIdAndSenderUserId( receiverId.id(),senderId.id())
                .map(JpaFriendRequestEntity::toDomain);
    }

}
