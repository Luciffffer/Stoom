package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby;

import be.kdg.ipj3.platform.backend.communication.api.ConversationId;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyMergedEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyStartRequestEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyStartedEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyUpdatedEvent;
import be.kdg.ipj3.platform.backend.lobby.FriendInvitedToLobbyEvent;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.AiPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.HumanPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.common.domain.match.MatchId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.*;

@AggregateRoot
public class Lobby extends be.kdg.ipj3.platform.backend.common.domain.AggregateRoot {
    @Identity
    private final LobbyId id;
    private final GameId gameId;

    private final LobbyType type;
    private String errorMessage;

    private final int maxPlayers;

    private MatchId matchId;
    private final List<HumanPlayer> humanPlayers;
    private final List<AiPlayer> aiPlayers;

    private boolean matchIntegrityViolation;
    private String matchIntegrityViolationMessage;

    private final String inviteCode;
    private LobbyStatus status;

    private LocalDateTime lastUpdatedAt;

    private ConversationId conversationId;

    public Lobby(
            LobbyId id,
            GameId gameId,
            LobbyType type,
            String errorMessage,
            int maxPlayers,
            MatchId matchId,
            List<HumanPlayer> players,
            List<AiPlayer> aiPlayers,
            boolean matchIntegrityViolation,
            String matchIntegrityViolationMessage,
            String inviteCode,
            LobbyStatus status,
            LocalDateTime lastUpdatedAt,
            ConversationId conversationId
    ) {
        Assert.notNull(id, "id must not be null");
        Assert.notNull(gameId, "gameId must not be null");
        Assert.notNull(type, "type must not be null");
        Assert.isTrue(maxPlayers > 0, "maxPlayers must be greater than 0");
        Assert.notNull(players, "players must not be null");
        Assert.notNull(status, "status must not be null");

        this.id = id;
        this.gameId = gameId;
        this.type = type;
        this.errorMessage = errorMessage;
        this.maxPlayers = maxPlayers;
        this.matchId = matchId;
        this.humanPlayers = new ArrayList<>(players);
        this.aiPlayers = new ArrayList<>(aiPlayers);
        this.matchIntegrityViolation = matchIntegrityViolation;
        this.matchIntegrityViolationMessage = matchIntegrityViolationMessage;
        this.inviteCode = inviteCode;
        this.status = status;
        this.lastUpdatedAt = lastUpdatedAt;
        this.conversationId = conversationId;
    }

    public static Lobby create(
            final GameId gameId,
            final LobbyType type,
            final int maxPlayers,
            final PlayerId firstPlayer,
            final MultiplayerType multiplayerType
    ) {
        if (multiplayerType == MultiplayerType.LOCAL && type != LobbyType.PRIVATE) {
            throw new IllegalStateException("Local games can only have private lobbies");
        }

        List<HumanPlayer> initialPlayers = new ArrayList<>();
        initialPlayers.add(new HumanPlayer(firstPlayer));

        String inviteCode = null;

        if (type == LobbyType.PRIVATE) {
            inviteCode = generateInviteCode();
        }

        return new Lobby(
                LobbyId.create(),
                gameId,
                type,
                null,
                maxPlayers,
                null,
                initialPlayers,
                new ArrayList<>(),
                false,
                null,
                inviteCode,
                LobbyStatus.PREGAME,
                LocalDateTime.now(),
                null
        );
    }

    // Setters & Updaters

    private static String generateInviteCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public void addPlayer(PlayerId playerId) {
        addPlayer(playerId, false);
    }

    public void addPlayer(PlayerId playerId, boolean isReady) {

        if (humanPlayers.stream().anyMatch(p -> p.getPlayerId().equals(playerId))) {
            throw new IllegalStateException("Player is already in the lobby");
        }

        if (status != LobbyStatus.PREGAME)
            throw new IllegalStateException("Cannot join a lobby that has already started");

        if (humanPlayers.size() + aiPlayers.size() >= maxPlayers) throw new IllegalStateException("Lobby is full");

        if (type == LobbyType.AI) throw new IllegalStateException("Cannot add players to an AI lobby");

        humanPlayers.add(new HumanPlayer(playerId, isReady));
        addDomainEvent(new LobbyUpdatedEvent(this.id));

    }

    public void checkAndStartGame() {
        if (humanPlayers.isEmpty()) return;
        startGameIfAllPlayersReady(humanPlayers.getFirst().getPlayerId());
    }

    public void removePlayer(PlayerId playerId) {
        if (status != LobbyStatus.PREGAME)
            throw new IllegalStateException("Cannot leave a lobby that has already started");

        boolean humanRemoved = humanPlayers.removeIf(p -> p.getPlayerId().equals(playerId));
        boolean aiRemoved = aiPlayers.removeIf(p -> p.playerId().equals(playerId));

        if (humanRemoved || aiRemoved) {
            addDomainEvent(new LobbyUpdatedEvent(this.id));
        }
    }


    public void addAiPlayer(String aiTypeId) {
        if (status != LobbyStatus.PREGAME)
            throw new IllegalStateException("Cannot add AI players to a lobby that has already started");

        if (type != LobbyType.AI)
            throw new IllegalStateException("Can only add AI players to AI lobbies");

        if (humanPlayers.size() + aiPlayers.size() >= maxPlayers)
            throw new IllegalStateException("Lobby is full");

        aiPlayers.add(new AiPlayer(PlayerId.create(), aiTypeId));

        addDomainEvent(new LobbyUpdatedEvent(this.id));
    }

    public void requestStart(PlayerId initiator) {
        if (status != LobbyStatus.PREGAME)
            throw new IllegalStateException("Game has already started");

        if (humanPlayers.size() + aiPlayers.size() < maxPlayers)
            throw new IllegalStateException("Not enough players to start the game");

        this.status = LobbyStatus.START_REQUESTED;
        this.lastUpdatedAt = LocalDateTime.now();

        addDomainEvent(new LobbyStartRequestEvent(
                this.id,
                this.gameId,
                this.humanPlayers.stream().map(HumanPlayer::getPlayerId).toList(),
                this.aiPlayers.stream().map(AiPlayer::aiTypeId).toList()));

        addDomainEvent(new LobbyUpdatedEvent(this.id));

    }

    public void start(MatchId matchId) {
        if (status != LobbyStatus.START_REQUESTED)
            throw new IllegalStateException("Game has not been started yet");

        this.matchId = matchId;
        this.status = LobbyStatus.INGAME;
        this.lastUpdatedAt = LocalDateTime.now();

        addDomainEvent(new LobbyStartedEvent(
                this.id,
                this.gameId
        ));
    }

    public void markAsFinished() {
        if (status != LobbyStatus.INGAME)
            throw new IllegalStateException("Game is not in progress");

        this.status = LobbyStatus.ENDED;
        this.lastUpdatedAt = LocalDateTime.now();

        addDomainEvent(new LobbyUpdatedEvent(this.id));
    }

    public void markAsError(String errorMessage) {
        this.status = LobbyStatus.ERROR;
        this.errorMessage = errorMessage;
        this.lastUpdatedAt = LocalDateTime.now();

        addDomainEvent(new LobbyUpdatedEvent(this.id));
    }

    public void markAsMergedIntoDifferentLobby(LobbyId targetLobbyId) {
        if (status == LobbyStatus.ENDED)
            throw new IllegalStateException("Cannot merge an ended lobby");

        this.status = LobbyStatus.MERGED;
        this.lastUpdatedAt = LocalDateTime.now();

        addDomainEvent(new LobbyMergedEvent(this.id, targetLobbyId));
    }

    public void updatePlayerReadyStatus(PlayerId playerId, boolean isReady) {

        HumanPlayer human = humanPlayers.stream()
                .filter(p -> p.getPlayerId().equals(playerId))
                .findFirst()
                .orElseThrow(playerId::notFound);

        validateReadyChangeAllowed();

        if (human.getIsReady() == isReady) {
            throw new IllegalStateException(
                    "Player is already " + (isReady ? "ready" : "not ready")
            );
        }

        human.setReady(isReady);
        this.lastUpdatedAt = LocalDateTime.now();

        addDomainEvent(new LobbyUpdatedEvent(this.id));

        startGameIfAllPlayersReady(playerId);
    }


    public void addConversation(ConversationId conversationId) {
        Assert.notNull(conversationId, "conversationId must not be null");
        if (this.conversationId != null) {
            throw new IllegalArgumentException("Conversation already exists for this lobby");
        }
        this.conversationId = conversationId;
    }

    public void inviteFriend(PlayerId inviterId, String inviterUsername, java.util.UUID invitedUserId) {
        if (type != LobbyType.PRIVATE) {
            throw new IllegalArgumentException("Public lobbies don't require invites");
        }

        if (humanPlayers.stream().noneMatch(p -> p.getPlayerId().equals(inviterId))) {
            throw new IllegalStateException("Only members of the lobby can invite friends");
        }

        if (status != LobbyStatus.PREGAME) {
            throw new IllegalStateException("Cannot invite friends to a lobby that has already started");
        }

        addDomainEvent(new FriendInvitedToLobbyEvent(
                inviterId.id(),
                inviterUsername,
                invitedUserId,
                this.id,
                this.gameId,
                this.inviteCode
        ));
    }

    public boolean mergeFrom(Lobby source) {
        if (source == null || source == this) {
            return false;
        }

        boolean modified = false;

        // Iterate through a copy of the source players to avoid ConcurrentModificationException
        List<HumanPlayer> playersToMove = new ArrayList<>(source.humanPlayers);

        for (HumanPlayer player : playersToMove) {
            if (this.isFull()) {
                break;
            }

            this.addPlayer(player.getPlayerId(), player.getIsReady());
            source.removePlayer(player.getPlayerId());
            modified = true;
        }

        if (source.getHumanPlayers().isEmpty()) {
            source.markAsMergedIntoDifferentLobby(this.id);
        }

        if (modified) {
            checkAndStartGame();
        }

        return modified;
    }

    public boolean isFull() {
        return humanPlayers.size() + aiPlayers.size() >= maxPlayers;
    }

    private void validateReadyChangeAllowed() {
        if (status == LobbyStatus.START_REQUESTED) {
            throw new IllegalStateException("Cannot change ready status when game start has been requested");
        }
        if (status == LobbyStatus.INGAME) {
            throw new IllegalStateException("Cannot change ready status when game is in progress");
        }
        if (status == LobbyStatus.ENDED) {
            throw new IllegalStateException("Cannot change ready status when game has ended");
        }
        if (status == LobbyStatus.ERROR) {
            throw new IllegalStateException("Cannot change ready status when lobby is in error state");
        }
    }

    private void startGameIfAllPlayersReady(PlayerId playerId) {
        boolean allReady = humanPlayers.stream().allMatch(HumanPlayer::getIsReady);

        if (allReady && humanPlayers.size() + aiPlayers.size() == maxPlayers) {
            requestStart(playerId);
        }
    }

    // Getters

    // Immutable getter!
    public List<HumanPlayer> getHumanPlayers() {
        return List.copyOf(humanPlayers);
    }

    public List<AiPlayer> getAiPlayers() {
        return List.copyOf(aiPlayers);
    }

    public LobbyId getId() {
        return id;
    }

    public GameId getGameId() {
        return gameId;
    }

    public LobbyType getType() {
        return type;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public MatchId getMatchId() {
        return matchId;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public LobbyStatus getStatus() {
        return status;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public ConversationId getConversationId() {
        return conversationId;
    }

    public boolean isMatchIntegrityViolation() {
        return matchIntegrityViolation;
    }

    public void handleIntegrityIssue(final boolean hasIntegrityIssue, final String integrityIssue) {
        this.matchIntegrityViolation = hasIntegrityIssue;
        this.matchIntegrityViolationMessage = integrityIssue;

        addDomainEvent(new LobbyUpdatedEvent(this.id));
    }

    public String getMatchIntegrityViolationMessage() {
        return matchIntegrityViolationMessage;
    }


}