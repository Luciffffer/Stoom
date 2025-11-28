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
    private final PlayerId hostPlayerId;
    private List<PlayerId> players;
    private final String inviteCode;

    public Lobby(LobbyId id, GameId gameId, LobbyType type, int maxPlayers, PlayerId hostPlayerId, List<PlayerId> players, String inviteCode) {
        Assert.notNull(id, "id must not be null");
        Assert.notNull(gameId, "gameId must not be null");
        Assert.notNull(type, "type must not be null");
        Assert.isTrue(maxPlayers > 0, "maxPlayers must be greater than 0");
        Assert.notNull(hostPlayerId, "host must not be null");
        Assert.notNull(players, "players must not be null");

        this.id = id;
        this.gameId = gameId;
        this.type = type;
        this.maxPlayers = maxPlayers;
        this.hostPlayerId = hostPlayerId;
        this.players = players;
        this.inviteCode = inviteCode;
    }

    public static Lobby create(final GameId gameId, final LobbyType type, final int maxPlayers, final PlayerId host) {

        List<PlayerId> initialPlayers = new ArrayList<>();
        initialPlayers.add(host);

        String inviteCode = null;

        if (type == LobbyType.PRIVATE) {
            inviteCode = generateInviteCode();
        }

        return new Lobby(LobbyId.create(), gameId, type, maxPlayers, host, initialPlayers, inviteCode);
    }

    private static String generateInviteCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public void addPlayer(PlayerId playerId) {
        if (players.size() >= maxPlayers) throw new IllegalStateException("Lobby is full");
        if (type == LobbyType.AI) throw new IllegalStateException("Cannot add players to an AI lobby");

        players.add(playerId);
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

    public PlayerId getHostPlayerId() {
        return hostPlayerId;
    }
}