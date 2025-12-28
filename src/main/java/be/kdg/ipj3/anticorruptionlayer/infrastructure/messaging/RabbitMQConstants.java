package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging;

public class RabbitMQConstants {
    // Exchanges
    public static final String GAME_EXCHANGE_NAME = "gameExchange";

    // Routing keys
    public static final String GAME_REGISTERED = "game.registered";

    // Queues (<consumer>.<purpose>)
    public static final String ACL_QUEUE = "acl.game-registered";
}
