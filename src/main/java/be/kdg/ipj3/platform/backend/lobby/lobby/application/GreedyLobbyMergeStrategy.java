package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.merge.LobbyMergeStrategy;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.merge.MergeResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class GreedyLobbyMergeStrategy implements LobbyMergeStrategy {

    @Override
    public MergeResult merge(List<Lobby> lobbies) {
        List<Lobby> eligibleLobbies = getEligibleLobbies(lobbies);
        
        // Optimization: Try to fill the fullest lobbies first
        eligibleLobbies.sort((l1, l2) -> Integer.compare(l2.getHumanPlayers().size(), l1.getHumanPlayers().size()));

        Set<Lobby> modified = new HashSet<>();
        Set<Lobby> deleted = new HashSet<>();

        // Iterate through each lobby and try to fill it using subsequent lobbies
        for (int i = 0; i < eligibleLobbies.size(); i++) {
            Lobby target = eligibleLobbies.get(i);

            // If this lobby was drained by a previous merge (marked for deletion), skip it
            if (deleted.contains(target)) {
                continue;
            }

            fillLobbyFromOthers(target, eligibleLobbies, i + 1, modified, deleted);

            if (modified.contains(target)) {
                target.checkAndStartGame();
            }
        }

        return new MergeResult(new ArrayList<>(modified), new ArrayList<>(deleted));
    }

    private List<Lobby> getEligibleLobbies(List<Lobby> lobbies) {
        return lobbies.stream()
                .filter(l -> l.getStatus() == LobbyStatus.PREGAME && !isFull(l))
                .collect(Collectors.toList());
    }

    private void fillLobbyFromOthers(Lobby target, List<Lobby> candidates, int startIndex, Set<Lobby> modified, Set<Lobby> deleted) {
        for (int j = startIndex; j < candidates.size(); j++) {
            if (isFull(target)) {
                break;
            }

            Lobby source = candidates.get(j);
            if (deleted.contains(source)) {
                continue;
            }

            boolean playersMoved = movePlayers(target, source);

            if (playersMoved) {
                modified.add(target);
                handleSourceLobbyState(target, source, modified, deleted);
            }
        }
    }

    private boolean movePlayers(Lobby target, Lobby source) {
        boolean changed = false;
        while (!source.getHumanPlayers().isEmpty() && !isFull(target)) {
            var playerToMove = source.getHumanPlayers().getFirst();
            target.addPlayer(playerToMove.getPlayerId(), playerToMove.getIsReady());
            source.removePlayer(playerToMove.getPlayerId());
            changed = true;
        }
        return changed;
    }

    private void handleSourceLobbyState(Lobby target, Lobby source, Set<Lobby> modified, Set<Lobby> deleted) {
        if (source.getHumanPlayers().isEmpty()) {
            source.markAsMergedIntoDifferentLobby(target.getId());
            deleted.add(source);
            modified.remove(source); // Ensure it's not in both lists
        } else {
            modified.add(source);
        }
    }

    private boolean isFull(Lobby lobby) {
        return lobby.getHumanPlayers().size() >= lobby.getMaxPlayers();
    }
}
