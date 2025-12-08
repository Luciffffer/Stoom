package be.kdg.ipj3.chess.backend.domain.aibot;

public record AiBot(
        AiBotId id,
        String difficultyLevel,
        String iconPath,
        int order
) {
}
