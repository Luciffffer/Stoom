package be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners.inputs;

public record AiBotInput(
        String id,
        String difficultyLevel,
        String iconPath,
        int order
) {
}
