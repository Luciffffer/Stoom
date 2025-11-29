package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.LobbyStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Service
public class LobbyMergeService {
    private static final Logger log = LoggerFactory.getLogger(LobbyMergeService.class);
    private final LobbyRepository lobbyRepository;

    public LobbyMergeService(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    @Scheduled(fixedRate = 2000)
    public void mergeLobbies() {

        log.info("Starting lobby merge process...");
        List<Lobby> allLobbies = lobbyRepository.findAll();
        if (allLobbies.isEmpty()) {
            log.info("No lobbies found, skipping merge.");
            return;
        }

        log.info("Total lobbies found: {}", allLobbies.size());


        // 3️⃣ Group lobbies by gameId
        Map<GameId, List<Lobby>> lobbiesByGame = allLobbies.stream()
                .collect(Collectors.groupingBy(Lobby::getGameId));

        for (Map.Entry<GameId, List<Lobby>> entry : lobbiesByGame.entrySet()) {
            List<Lobby> lobbiesForGame = entry.getValue();

            log.info("Processing {} lobbies for game {}", lobbiesForGame.size(), entry.getKey().id());


            if (lobbiesForGame.size() <= 1) {
                log.info("Only one lobby for game {}, skipping merge.", entry.getKey().id());
                continue; // No need to merge if there's only one lobby for this game
            }

            mergeLobbiesForGame(lobbiesForGame);

        }
        log.info("Lobby merge process finished.");


    }

    private void mergeLobbiesForGame(List<Lobby> lobbiesForGame) {
        // Make a mutable list of eligible lobbies
        List<Lobby> remaining = lobbiesForGame.stream()
                .filter(l -> l.getStatus() == LobbyStatus.PREGAME && l.getPlayers().size() < l.getMaxPlayers())
                .collect(Collectors.toCollection(ArrayList::new));

        if (remaining.isEmpty()) {
            log.info("No eligible lobbies to merge for game {}", lobbiesForGame.get(0).getGameId().id());
            return;
        }

        log.info("Merging {} eligible lobbies for game {}", remaining.size(), lobbiesForGame.get(0).getGameId().id());

        for (int i = 0; i < remaining.size(); i++) {
            Lobby base = remaining.get(i);
            log.info("Base lobby {} has {} players", base.getId(), base.getPlayers().size());

            for (int j = i + 1; j < remaining.size(); j++) {
                Lobby next = remaining.get(j);
                log.info("Considering merging lobby {} with {} players into base lobby {}", next.getId(), next.getPlayers().size(), base.getId());

                // Move PlayerIds from next lobby to base lobby
                while (!next.getPlayers().isEmpty() && base.getPlayers().size() < base.getMaxPlayers()) {
                    base.addPlayer(next.getPlayers().get(0)); // get first PlayerId
                    next.removePlayer(next.getPlayers().get(0)); // remove first PlayerId
                    log.info("Moved player from lobby {} to base lobby {}", next.getId(), base.getId());
                }

                if (next.getPlayers().isEmpty()) {
                    lobbyRepository.delete(next);
                    log.info("Deleted empty lobby {}", next.getId());
                    remaining.remove(j);
                    j--; // adjust index
                }

                if (base.getPlayers().size() >= base.getMaxPlayers()) {
                    log.info("Base lobby {} reached max capacity ({})", base.getId(), base.getMaxPlayers());
                    break;
                }
            }

            lobbyRepository.save(base);
            log.info("Saved base lobby {} with {} players", base.getId(), base.getPlayers().size());
        }
    }



}
