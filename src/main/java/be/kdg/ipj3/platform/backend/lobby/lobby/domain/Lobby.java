package be.kdg.ipj3.platform.backend.lobby.lobby.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@AggregateRoot
public class Lobby {
    @Identity
    private final LobbyId id;
    private final GameId gameId;
    private final LobbyType type;
    private final int maxPlayers;
    private List<PlayerId> players;
    private final String inviteCode;
    private LobbyStatus status;

    public Lobby(LobbyId id, GameId gameId, LobbyType type, int maxPlayers, List<PlayerId> players, String inviteCode, LobbyStatus status) {
        Assert.notNull(id, "id must not be null");
        Assert.notNull(gameId, "gameId must not be null");
        Assert.notNull(type, "type must not be null");
        Assert.isTrue(maxPlayers > 0, "maxPlayers must be greater than 0");
        Assert.notNull(players, "players must not be null");
        Assert.notNull(status, "status must not be null");

        this.id = id;
        this.gameId = gameId;
        this.type = type;
        this.maxPlayers = maxPlayers;
        this.players = new ArrayList<>(players);
        this.inviteCode = inviteCode;
        this.status = status;

    }


    public static Lobby create(final GameId gameId, final LobbyType type, final int maxPlayers, final PlayerId firstPlayer) {

        List<PlayerId> initialPlayers = new ArrayList<>();
        initialPlayers.add(firstPlayer);

        String inviteCode = null;

        if (type == LobbyType.PRIVATE) {
            inviteCode = generateInviteCode();
        }

        return new Lobby(LobbyId.create(), gameId, type, maxPlayers, initialPlayers, inviteCode, LobbyStatus.PREGAME);
    }

    private static String generateInviteCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public void addPlayer(PlayerId playerId) {
        if (status != LobbyStatus.PREGAME)
            throw new IllegalStateException("Cannot join a lobby that has already started");
        if (players.contains(playerId)) throw new IllegalStateException("Player is already in the lobby");
        if (players.size() >= maxPlayers) throw new IllegalStateException("Lobby is full");
        if (type == LobbyType.AI) throw new IllegalStateException("Cannot add players to an AI lobby");
        players.add(playerId);
    }

    public void removePlayer(PlayerId playerId) {
        if (status != LobbyStatus.PREGAME)
            throw new IllegalStateException("Cannot leave a lobby that has already started");
        players.remove(playerId);
    }

    public void startGame(PlayerId playerId) {
        if (status != LobbyStatus.PREGAME) throw new IllegalStateException("Game has already started");
        if (players.size() < maxPlayers && type != LobbyType.AI)
            throw new IllegalStateException("Not enough players to start the game");

        status = LobbyStatus.INGAME;
    }

    // Immutable getter!
    public List<PlayerId> getPlayers() {
        return List.copyOf(players);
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

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public LobbyStatus getStatus() {
        return status;
    }
}