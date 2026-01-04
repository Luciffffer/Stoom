package be.kdg.ipj3.platform.backend.user.profile.api.web.dtos;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.util.UUID;

public record UserSearchResultDto(
        UUID id,
        String username,
        String avatarUrl,
        String avatarFrameUrl) {
    public static UserSearchResultDto from(User user, String avatarFrameUrl, PublicFileManager publicFileManager) {
        return new UserSearchResultDto(
                user.getUserId().id(),
                user.getUsername().username(),
                publicFileManager.getPublicUrl(user.getProfile().getAvatarPath()),
                avatarFrameUrl);
    }
}
