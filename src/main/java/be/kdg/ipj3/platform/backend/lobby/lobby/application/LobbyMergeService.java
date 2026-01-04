package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.merge.LobbyMergeStrategy;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.merge.MergeResult;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Transactional
@Service
public class LobbyMergeService {
    private static final Logger log = LoggerFactory.getLogger(LobbyMergeService.class);
    private final LobbyRepository lobbyRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final LobbyMergeStrategy lobbyMergeStrategy;

    public LobbyMergeService(LobbyRepository lobbyRepository, DomainEventPublisher domainEventPublisher, LobbyMergeStrategy lobbyMergeStrategy) {
        this.lobbyRepository = lobbyRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.lobbyMergeStrategy = lobbyMergeStrategy;
    }


    @Scheduled(fixedDelay = 3000)
    @SchedulerLock(name = "LobbyMergeService_mergeLobbies", lockAtLeastFor = "PT5S", lockAtMostFor = "PT10S")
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
            log.info("Merged {} lobbies for game {}", lobbiesForGame.size(), entry.getKey().value());

        }
        log.info("Lobby merge process finished.");
    }

    private void mergeLobbiesForGame(List<Lobby> lobbiesForGame) {
        MergeResult result = lobbyMergeStrategy.merge(lobbiesForGame);

        if (!result.deleted().isEmpty()) {
            lobbyRepository.deleteAll(result.deleted());
            domainEventPublisher.publishEvents(result.deleted());
        }

        if (!result.modified().isEmpty()) {
            lobbyRepository.saveAll(result.modified());
            domainEventPublisher.publishEvents(result.modified());
        }
    }
}