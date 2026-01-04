package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.jmolecules.ddd.annotation.ValueObject;

 @ValueObject
public record NotificationPreferences(boolean inApp, boolean email) {
    public static NotificationPreferences defaultSettings() {
        return new NotificationPreferences(true, true);
    }
}
