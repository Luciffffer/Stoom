package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateInvitationRequest(
        @NotNull UUID friendId) {
}
