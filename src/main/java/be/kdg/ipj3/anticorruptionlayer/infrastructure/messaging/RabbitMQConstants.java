package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging;

public class RabbitMQConstants {
    // Exchanges
    public static final String GAME_EXCHANGE_NAME = "gameExchange";
    public static final String GAME_EVENTS_EXCHANGE_NAME = "game.events";
    public static final String ACHIEVEMENT_EVENTS_EXCHANGE_NAME = "achievement.events";
    public static final String LOBBY_EVENTS_EXCHANGE_NAME = "lobby.events";

    // Queues
    public static final String GAME_REGISTERED_QUEUE = "acl.game-registration";
    public static final String ACHIEVEMENT_ACQUIRED_QUEUE = "acl.achievement-acquisition";
    public static final String GAME_QUEUE_NAME = "game.chess";

    // Routing keys
    public static final String GAME_REGISTERED = "game.registered";
    public static final String ACHIEVEMENT_ACQUIRED = "achievement.acquired";

    private RabbitMQConstants() {
        // Prevent instantiation
    }
}
