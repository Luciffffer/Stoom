package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging;

public class RabbitMQConstants {
    // Exchanges
    public static final String ACHIEVEMENT_EVENTS_EXCHANGE_NAME = "achievement.events";
    public static final String PLATFORM_EVENTS_EXCHANGE_NAME = "platform.events";

    // Routing keys
    public static final String ACHIEVEMENT_UNLOCKED = "achievement.unlocked";

    // Queues (<consumer>.<purpose>)
    public static final String ACHIEVEMENTS_QUEUE = "platform.achievements";
}
