package be.kdg.ipj3.platform.backend.game.gameregistry.api.web.dto;

import be.kdg.ipj3.platform.backend.game.api.dtos.AchievementDto;
import be.kdg.ipj3.platform.backend.game.api.dtos.AiBotDto;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameSpecsDto;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record GameRegistrationRequest(
        @NotBlank(message = "Game ID must not be blank")
        String gameId,

        @NotBlank(message = "Game api base URL must not be blank")
        @Pattern(regexp = "^(http|https)://.*$", message = "Game api base URL must be a valid URL starting with http:// or https://")
        String baseUrl,

        @NotBlank(message = "Game health check url must not be blank")
        @Pattern(regexp = "^(http|https)://.*$", message = "Game health check url must be a valid URL starting with http:// or https://")
        String healthCheckUrl,

        @NotBlank(message = "Game frontend play mount URL must not be blank")
        @Pattern(regexp = "^(http|https)://.*$", message = "Game frontend play mount url must be a valid URL starting with http:// or https://")
        String frontendPlayMountUrl,

        @NotNull(message = "Version must not be null")
        @Min(value = 1, message = "Version must be at least 1")
        int version,

        MultiplayerType multiplayerType,

        @Valid
        @NotNull(message = "Game specifications must not be null")
        GameSpecsDto gameSpecs,

        @Valid
        List<AchievementDto> achievements,

        @Valid
        List<AiBotDto> supportedAiBots,

        @NotBlank(message = "Game rules must not be blank")
        String gameRules,

        Boolean supportsPlayerStats,

        Boolean supportsMatchReviews
) {
}
