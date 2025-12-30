package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;

import java.sql.Timestamp;
import java.util.List;

public interface GameRegisteredEventHandler {
    void handleGameRegistered(GameRegistrationId registrationId, Timestamp timestamp, String pictureUrl, List<Achievement> achievements);
}
