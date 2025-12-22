package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjection;

import java.util.List;

public record LobbyWithPlayerProjectionData(Lobby lobby, List<PlayerProjection> playerProjections) {
}
