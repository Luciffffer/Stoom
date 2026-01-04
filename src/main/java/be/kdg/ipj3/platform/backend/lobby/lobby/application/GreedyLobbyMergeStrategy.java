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

        // Prioritize filling larger lobbies first (Greedy approach)
        eligibleLobbies.sort((l1, l2) -> Integer.compare(l2.getHumanPlayers().size(), l1.getHumanPlayers().size()));

        Set<Lobby> modifiedLobbies = new HashSet<>();
        Set<Lobby> deletedLobbies = new HashSet<>();

        for (int i = 0; i < eligibleLobbies.size(); i++) {
            Lobby targetLobby = eligibleLobbies.get(i);

            if (deletedLobbies.contains(targetLobby)) {
                continue;
            }

            // Try to merge subsequent lobbies into this target
            for (int j = i + 1; j < eligibleLobbies.size(); j++) {
                if (targetLobby.isFull()) {
                    break;
                }

                Lobby sourceLobby = eligibleLobbies.get(j);
                if (deletedLobbies.contains(sourceLobby)) {
                    continue;
                }

                attemptMerge(targetLobby, sourceLobby, modifiedLobbies, deletedLobbies);
            }
        }

        return new MergeResult(new ArrayList<>(modifiedLobbies), new ArrayList<>(deletedLobbies));
    }

    private void attemptMerge(Lobby targetLobby, Lobby sourceLobby, Set<Lobby> modified, Set<Lobby> deleted) {
        // Delegate the mechanics to the Domain Entity
        boolean merged = targetLobby.mergeFrom(sourceLobby);

        if (merged) {
            modified.add(targetLobby);

            // Check if source was emptied (and thus effectively deleted)
            if (sourceLobby.getStatus() == LobbyStatus.MERGED) {
                deleted.add(sourceLobby);
                modified.remove(sourceLobby); // Ensure a deleted lobby isn't marked as modified
            } else {
                // Source lobby gave up players but wasn't fully emptied
                modified.add(sourceLobby);
            }
        }
    }

    private List<Lobby> getEligibleLobbies(List<Lobby> lobbies) {
        return lobbies.stream()
                .filter(l -> l.getStatus() == LobbyStatus.PREGAME && !l.isFull())
                .collect(Collectors.toList());
    }
}
