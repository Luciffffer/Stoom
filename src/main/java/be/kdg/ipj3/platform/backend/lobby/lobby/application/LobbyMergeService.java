package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Transactional
@Service
public class LobbyMergeService {
    private static final Logger log = LoggerFactory.getLogger(LobbyMergeService.class);
    private final LobbyRepository lobbyRepository;
    private final DomainEventPublisher domainEventPublisher;

    public LobbyMergeService(LobbyRepository lobbyRepository, DomainEventPublisher domainEventPublisher) {
        this.lobbyRepository = lobbyRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Scheduled(fixedDelay = 2000)
    public void mergeLobbies() {

        log.debug("Starting lobby merge process...");
        List<Lobby> allLobbies = lobbyRepository.findAllPublicLobbiesInPreGameStatus();
        if (allLobbies.isEmpty()) {
            log.debug("No lobbies found, skipping merge.");
            return;
        }

        // Group lobbies by gameId
        Map<GameId, List<Lobby>> lobbiesByGame = allLobbies.stream()
                .collect(Collectors.groupingBy(Lobby::getGameId));

        for (Map.Entry<GameId, List<Lobby>> entry : lobbiesByGame.entrySet()) {
            List<Lobby> lobbiesForGame = entry.getValue();


            if (lobbiesForGame.size() <= 1) {
                continue; // No need to merge if there's only one lobby for this game
            }

            mergeLobbiesForGame(lobbiesForGame);
            log.info("Merged {} lobbies for game {}", lobbiesForGame.size(), entry.getKey().id());

        }
        log.info("Lobby merge process finished.");
    }

    private void mergeLobbiesForGame(List<Lobby> lobbiesForGame) {
        // Make a mutable list of eligible lobbies
        List<Lobby> remaining = lobbiesForGame.stream()
                .filter(l -> l.getStatus() == LobbyStatus.PREGAME && l.getHumanPlayers().size() < l.getMaxPlayers())
                .collect(Collectors.toCollection(ArrayList::new));

        if (remaining.isEmpty()) {
            log.debug("No eligible lobbies to merge for game {}", lobbiesForGame.get(0).getGameId().id());
            return;
        }

        for (int i = 0; i < remaining.size(); i++) {
            Lobby base = remaining.get(i);
            boolean modified = false;

            for (int j = i + 1; j < remaining.size(); j++) {
                Lobby next = remaining.get(j);

                while (!next.getHumanPlayers().isEmpty() && base.getHumanPlayers().size() < base.getMaxPlayers()) {
                    var playerToMove = next.getHumanPlayers().getFirst();
                    base.addPlayer(playerToMove.getPlayerId(), playerToMove.getIsReady());
                    next.removePlayer(playerToMove.getPlayerId());
                    modified = true;
                }

                if (next.getHumanPlayers().isEmpty()) {
                    next.markAsMergedIntoDifferentLobby(base.getId());
                    lobbyRepository.delete(next);
                    domainEventPublisher.publishEvents(next);
                    remaining.remove(j);
                    j--;
                    modified = true;
                }

                if (base.getHumanPlayers().size() >= base.getMaxPlayers()) {
                    break;
                }
            }

            if (modified) {
                base.checkAndStartGame();
                lobbyRepository.save(base);
                domainEventPublisher.publishEvents(base);
            }
        }
    }
}