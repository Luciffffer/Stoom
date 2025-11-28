package be.kdg.ipj3.tictactoe.backend.domain.achievement;


public class Achievement {
    private final String id;

    private final String name;

    private final String description;

    private final String iconUrl;

    public Achievement(String id, String name, String description,  String iconUrl) {
        this.description = description;
        this.id = id;
        this.name = name;
        this.iconUrl = iconUrl;
    }

    public String getDescription() { return description; }

    public String getIconUrl() {return iconUrl; }

    public String getId() { return id; }

    public String getName() { return name; }

    @Override
    public String toString() {
        return "Achievement{" +
                "description='" + description + '\'' +
                ", id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", iconUrl='" + iconUrl + '\'' +
                '}';
    }
}
