package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging;

public class RabbitMQConstants {
    // Exchanges
    public static final String GAME_EXCHANGE_NAME = "gameExchange";
    public static final String GAME_EVENTS_EXCHANGE_NAME = "game.events";
    public static final String LOBBY_EVENTS_EXCHANGE_NAME = "lobby.events";

    // Queues
    public static final String ACL_QUEUE = "acl.game-registered";
    public static final String GAME_QUEUE_NAME = "game.chess";

    // Routing keys
    public static final String GAME_REGISTERED = "game.registered";

    private RabbitMQConstants() {
        // Prevent instantiation
    }
}
