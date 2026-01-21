package be.kdg.ipj3.chess.backend.infrastructure.messaging;

public class RabbitMQConstants {

    // Exchanges
    public static final String GAME_EVENTS_EXCHANGE_NAME = "game.events";
    public static final String ACHIEVEMENT_EVENTS_EXCHANGE_NAME = "achievement.events";
    public static final String LOBBY_EVENTS_EXCHANGE_NAME = "lobby.events";

    // Queues
    public static final String GAME_QUEUE_NAME = "game.blitz-chess";

}
