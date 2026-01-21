package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto;

// TODO: I'd like to see AI players and friends be interchangeable in the future
// E.g. 2 AI players, 1 friend, and host

import java.util.List;

public record MatchCreationRequest(
        boolean isAiGame,
        List<UserDto> users
) {
}
