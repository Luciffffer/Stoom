package be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners.inputs;

public record AchievementInput(
        String id,
        String name,
        String description,
        String iconPath
) {
}
