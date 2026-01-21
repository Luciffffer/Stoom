package be.kdg.ipj3.tictactoe.backend.domain.aibot;

public class AiBot {

    private final String id;
    private final String difficultyLevel;
    private final String iconUrl;
    private final int displayOrder;

    public AiBot(String id, String difficultyLevel, String iconUrl, int displayOrder) {
        this.id = id;
        this.difficultyLevel = difficultyLevel;
        this.iconUrl = iconUrl;
        this.displayOrder = displayOrder;
    }

    public String getId() {
        return id;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    @Override
    public String toString() {
        return "AiBot{" +
                "id='" + id + '\'' +
                ", difficultyLevel='" + difficultyLevel + '\'' +
                ", iconUrl='" + iconUrl + '\'' +
                ", displayOrder=" + displayOrder +
                '}';
    }
}
