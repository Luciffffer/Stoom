package be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.gameregistration.jpa;

import jakarta.persistence.Embeddable;

@Embeddable
public class JpaAchievement {
    private String code;
    private String name;
    private String description;
    private String iconUrl;

    public JpaAchievement() {
    }

    public JpaAchievement(String code, String name, String description, String iconUrl) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.iconUrl = iconUrl;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }
}
