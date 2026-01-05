package be.kdg.ipj3.chess.backend.application.match;

import be.kdg.ipj3.chess.backend.application.match.query.MatchStateDto;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotRepository;
import be.kdg.ipj3.chess.backend.domain.exception.NotFoundException;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.board.FENGenerator;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.domain.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;

@Service
public class MatchQueryService {

    private final MatchRepository matches;
    private final UserRepository users;
    private final AiBotRepository aiBots;

    @Value("${service.registration.baseUrl}")
    private String baseUrl;

    public MatchQueryService(
            final MatchRepository matches,
            final UserRepository users,
            final AiBotRepository aiBots
    ) {
        this.matches = matches;
        this.users = users;
        this.aiBots = aiBots;
    }

    public MatchStateDto getMatchState(MatchId matchId) {
        var match = matches.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match with id " + matchId.value() + " not found"));

        var fen = FENGenerator.generate(match.getBoard());

        var whitePlayerView = getPlayerView(match.getWhitePlayer());
        var blackPlayerView = getPlayerView(match.getBlackPlayer());
        var lastMove = match.getLastMoveRecord();

        return new MatchStateDto(
                match.getId(),
                fen,
                match.getStatus(),
                match.getResult(),
                whitePlayerView,
                blackPlayerView,
                lastMove,
                match.calculateNextTimeOut(),
                match.getMoveNumber()
        );

    }

    private MatchStateDto.PlayerDto getPlayerView(Player player) {
        if (player.isHuman()) {
            var user = users.findById(player.getUserId())
                    .orElseThrow(() -> new NotFoundException("User with id " + player.getUserId().value() + " not found"));
            return new MatchStateDto.PlayerDto(
                    user.getId().value().toString(),
                    user.getDisplayName(),
                    user.getProfilePictureUrl(),
                    user.getElo(),
                    false,
                    player.getTimeRemaining().getSeconds(),
                    player.getStartingElo(),
                    player.getEloDelta()
            );
        } else {
            var aiBot = aiBots.findById(player.getAiBotId())
                    .orElseThrow(() -> new NotFoundException("AI Bot with id " + player.getAiBotId().value() + " not found"));
            return new MatchStateDto.PlayerDto(
                    aiBot.id().value(),
                    aiBot.difficultyLevel(),
                    URI.create("/static/play/blitz-chess/" + aiBot.iconPath()),
                    0,
                    true,
                    0,
                    null,
                    null
            );
        }
    }

}
