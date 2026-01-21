package be.kdg.ipj3.tictactoe.backend.infrastructure.messaging;

public class RabbitMQConstants {
    // Exchanges
    public static final String GAME_EVENTS_EXCHANGE_NAME = "game.events";
    public static final String LOBBY_EVENTS_EXCHANGE_NAME = "lobby.events";
    public static final String ACHIEVEMENT_EVENTS_EXCHANGE_NAME = "achievement.events";

    // Routing keys
    public static final String GAME_STARTED_KEY = "game.started";
    public static final String GAME_FINISHED_KEY = "game.finished";
    public static final String ACHIEVEMENT_UNLOCKED_KEY = "achievement.unlocked";

    // Queues (<consumer>.<purpose>)
    public static final String ACHIEVEMENTS_QUEUE = "analytics.game";
    public static final String GAME_QUEUE_NAME = "game.tictactoe";
}
