package be.kdg.ipj3.platform.backend.user.profile.application.dtos;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserSearchResult;

import java.util.UUID;

/**
 * DTO for user search results with relationship status.
 */
public record UserSearchResultDto(
        UUID id,
        String username,
        String avatarUrl,
        String avatarFrameUrl,
        RelationshipStatus relationshipStatus,
        UUID friendRequestId) {
    public static UserSearchResultDto from(
            UserSearchResult result,
            PublicFileManager publicFileManager,
            String avatarFrameUrl) {
        return new UserSearchResultDto(
                result.userId().id(),
                result.username(),
                publicFileManager.getPublicUrl(result.avatarPath()),
                avatarFrameUrl,
                RelationshipStatus.valueOf(result.relationshipStatus()),
                result.friendRequestId());
    }
}
