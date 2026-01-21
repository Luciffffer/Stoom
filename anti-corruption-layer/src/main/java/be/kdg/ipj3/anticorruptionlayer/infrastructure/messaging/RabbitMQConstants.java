package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging;

public class RabbitMQConstants {
    // Exchanges
    public static final String GAME_EXCHANGE_NAME = "gameExchange";
    public static final String GAME_EVENTS_EXCHANGE_NAME = "game.events";
    public static final String ACHIEVEMENT_EVENTS_EXCHANGE_NAME = "achievement.events";
    public static final String LOBBY_EVENTS_EXCHANGE_NAME = "lobby.events";

    // Queues
    public static final String GAME_REGISTERED_QUEUE = "acl.game-registration";
    public static final String GAME_CREATED_QUEUE = "acl.match-creation";
    public static final String GAME_ENDED_QUEUE = "acl.game-endings";
    public static final String GAME_UPDATED_QUEUE = "acl.game-updates";
    public static final String GAME_MOVE_MADE_QUEUE = "acl.game-move-made";
    public static final String ACHIEVEMENT_ACQUIRED_QUEUE = "acl.achievement-acquisition";
    public static final String GAME_QUEUE_NAME = "game.chess";

    // Routing keys
    public static final String GAME_REGISTERED = "game.registered";
    public static final String GAME_CREATED = "game.created";
    public static final String GAME_ENDED = "game.ended";
    public static final String GAME_UPDATED = "game.player.names.updated";
    public static final String ACHIEVEMENT_ACQUIRED = "achievement.acquired";
    public static final String GAME_MOVE_MADE = "move.made";

    private RabbitMQConstants() {
        // Prevent instantiation
    }
}
