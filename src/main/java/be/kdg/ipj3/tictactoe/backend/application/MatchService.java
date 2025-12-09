package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.application.dtos.MatchDto;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.exception.NotFoundException;
import be.kdg.ipj3.tictactoe.backend.domain.match.*;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.events.SessionsCreatedEvent;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.AiPlayerClient;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AiMoveRequest;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AiMoveResponse;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Service
@Transactional
public class MatchService {
    private final MatchRepository matchRepository;
    private final SessionRepository sessionRepository;
    private final ApplicationEventPublisher publisher;
    private final AiPlayerClient aiPlayerClient;

    public MatchService(MatchRepository matchRepository, SessionRepository sessionRepository, ApplicationEventPublisher publisher, AiPlayerClient aiPlayerClient) {
        this.matchRepository = matchRepository;
        this.sessionRepository = sessionRepository;
        this.publisher = publisher;
        this.aiPlayerClient = aiPlayerClient;
    }

    /**
     * When all sessions are created for a match, we need to start the match.
     * The {@link TransactionalEventListener} with {@link TransactionPhase#AFTER_COMMIT} ensures
     * this runs only after the session creation transaction has finished successfully.*
     * @param event the SessionsCreatedEvent containing session IDs and match type
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW) // independent transaction
    public void handleSessionsCreated(SessionsCreatedEvent event) {
        // Initialize match new match
        MatchType matchType = event.getAiMatch() ? MatchType.AI : MatchType.PVP;
        Match match = new Match();
        match.startGame(event.getSessionIds(), matchType, null); // No AI difficulty from event

        // Publish all domain events generated during match start
        match.getDomainEvents().forEach(publisher::publishEvent);
        match.clearDomainEvents();

        matchRepository.save(match);
    }

    public Match createMatch(List<SessionId> sessionIds, MatchType matchType, String aiDifficulty) {
        Match match = new Match();
        match.startGame(sessionIds, matchType, aiDifficulty);

        // publish domain events produced by match
        match.getDomainEvents().forEach(publisher::publishEvent);
        match.clearDomainEvents();

        matchRepository.save(match);
        return match;
    }

    public void playMove(MatchId matchId, SessionId sessionId, int row, int col) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        if (session.getSymbol() == null) {
            throw new IllegalStateException("Session has no symbol assigned: " + sessionId);
        }

        // HUMAN MOVE
        match.makeMove(sessionId, session.getSymbol(), row, col);

        // publish domain events produced by match
        match.getDomainEvents().forEach(publisher::publishEvent);
        match.clearDomainEvents();

        matchRepository.save(match);

        // --- AI TURN HANDLING ---
        if (match.getMatchType() == MatchType.AI
                && match.getCurrentPlayer() == null
                && !match.getIsOver()) {

            playAiMove(match);
        }
    }

    private void playAiMove(Match match) {
        // Safety checks
        if (match.getMatchType() != MatchType.AI) {
            throw new IllegalStateException("playAiMove called for non-AI match");
        }
        if (match.getIsOver()) {
            return;
        }
        if (match.getCurrentPlayer() != null) {
            throw new IllegalStateException("AI move requested while it's not AI's turn");
        }

        Symbol aiSymbol = match.getAiSymbol();
        if (aiSymbol == null) {
            throw new IllegalStateException("AI symbol is not set for this match");
        }

        // Bord ophalen
        String[][] grid = match.getBoard().getGrid();

        // Get AI difficulty (default hard)
        String difficulty = match.getAiDifficulty() != null ? match.getAiDifficulty() : "hard";

        // building a Request for AI-service
        AiMoveRequest request = new AiMoveRequest(
                "tic_tac_toe",
                difficulty,
                aiSymbol.name(),
                grid
        );

        // Call to the AI-container
        AiMoveResponse response = aiPlayerClient.getBestMove(request);

        if (response == null || response.bestMove() == null || response.bestMove().length != 2) {
            throw new IllegalStateException("AI service returned invalid best_move");
        }

        int row = response.bestMove()[0];
        int col = response.bestMove()[1];

        // doing the AI move in domain
        match.makeAiMove(aiSymbol, row, col);

        // events publishen
        match.getDomainEvents().forEach(publisher::publishEvent);
        match.clearDomainEvents();

        // save new state
        matchRepository.save(match);
    }

    @Transactional
    public void resign(MatchId matchId, SessionId sessionId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        // Perform resign
        match.resign(sessionId);

        // publish events
        match.getDomainEvents().forEach(publisher::publishEvent);
        match.clearDomainEvents();

        // persist
        matchRepository.save(match);
    }

    /* Fetches the MatchDto for the match associated with the given session ID.
     * Handles both PVP and AI match types, returning appropriate opponent info.
     */
    public MatchDto getMatchOfSession(SessionId requestSessionId) {
        // Fetch Match and Current Player Session
        Match match = matchRepository.findBySessionId(requestSessionId)
                .orElseThrow(() -> new IllegalArgumentException("No match found for session ID: " + requestSessionId.id()));

        UserId currentPlayer = null;

        // Convert Current Player SessionId to UserId if not null (null when ai match)
        if(match.getCurrentPlayer() != null){
            Session currentPlayerSession = fetchSession(match.getCurrentPlayer());
            currentPlayer = currentPlayerSession.getUserId();
        }

        // Convert Winner SessionId to UserId (if any)
        UserId winnerUserId = determineWinnerUserId(match.getWinner());

        //  Handle PVP vs. AI and create DTO
        if (match.getMatchType() == MatchType.PVP) {
            // Find the opponent's SessionId
            SessionId opponentSessionId = match.getSessionIds().stream()
                    .filter(sid -> !sid.equals(requestSessionId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No opponent session found for session ID: " + requestSessionId.id()));

            // Fetch opponent session
            System.out.println("fetching opponent session for id in PVP: " + opponentSessionId.id());
            Session opponentSession = fetchSession(opponentSessionId);

            // Return DTO with opponent info
            return MatchDto.from(match, currentPlayer, winnerUserId,
                    opponentSession.getUserId(),
                    opponentSession.getUsername(),
                    opponentSession.getSymbol());
        }

        // AI match, no opponent info
        return MatchDto.from(match, currentPlayer, winnerUserId, null, null, null);
    }

    private Session fetchSession(SessionId sessionId) {
        if (sessionId == null) {
            throw new IllegalArgumentException("Cannot fetch session for a null SessionId.");
        }
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session ID does not exist in db: " + sessionId.id()));
    }

    private UserId determineWinnerUserId(SessionId winnerSessionId) {
        if (winnerSessionId == null) {
            return null;
        }

        // Fetch the winner's session and get the UserId
        Session winnerSession = fetchSession(winnerSessionId);
        return winnerSession.getUserId();
    }

    public Session getSessionByUserIdAndMatchId(UserId userId, MatchId matchId) {
        return sessionRepository.findByUserIdAndMatchId(
                userId,
                matchId
        )
                .orElseThrow(() -> new NotFoundException("No session found for userId: " + userId.id()));
    }
}
