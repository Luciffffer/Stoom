package be.kdg.ipj3.platform.backend.user.profile.domain;

import be.kdg.ipj3.platform.backend.user.api.UserId;

import java.util.UUID;

/**
 * Domain-level result for user search with relationship status.
 * Used to transfer data from infrastructure to application layer.
 */
public record UserSearchResult(
        UserId userId,
        String username,
        String avatarPath,
        String relationshipStatus,
        UUID friendRequestId) {
}
