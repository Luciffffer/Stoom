package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.merge;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;

import java.util.List;

public record MergeResult(List<Lobby> modified, List<Lobby> deleted) {
}
