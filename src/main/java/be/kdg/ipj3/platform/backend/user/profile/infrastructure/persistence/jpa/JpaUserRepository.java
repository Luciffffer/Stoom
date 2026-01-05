package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<JpaUserEntity, UUID> {

  @Query(value = """
      SELECT u.id, u.username, p.avatar_url as avatarPath,
        CASE
          WHEN f.id IS NOT NULL THEN 'FRIEND'
          WHEN fr_sent.id IS NOT NULL THEN 'REQUEST_SENT'
          WHEN fr_received.id IS NOT NULL THEN 'REQUEST_RECEIVED'
          ELSE 'NONE'
        END as relationshipStatus,
        COALESCE(fr_sent.id, fr_received.id) as friendRequestId
      FROM users u
      LEFT JOIN profiles p ON u.id = p.user_id
      LEFT JOIN friendships f ON (f.useraid = :currentUserId AND f.userbid = u.id)
                              OR (f.useraid = u.id AND f.userbid = :currentUserId)
      LEFT JOIN friend_requests fr_sent ON fr_sent.sender_user_id = :currentUserId
                                        AND fr_sent.receiver_user_id = u.id
                                        AND fr_sent.status = 'PENDING'
      LEFT JOIN friend_requests fr_received ON fr_received.sender_user_id = u.id
                                            AND fr_received.receiver_user_id = :currentUserId
                                            AND fr_received.status = 'PENDING'
      WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))
        AND u.id != :currentUserId
      """, nativeQuery = true)
  List<UserSearchProjection> searchUsersWithRelationship(
      @Param("query") String query,
      @Param("currentUserId") UUID currentUserId);

  interface UserSearchProjection {
    UUID getId();

    String getUsername();

    String getAvatarPath();

    String getRelationshipStatus();

    UUID getFriendRequestId();
  }
}
