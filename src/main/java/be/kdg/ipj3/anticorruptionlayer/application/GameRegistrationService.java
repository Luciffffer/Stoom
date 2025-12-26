package be.kdg.ipj3.anticorruptionlayer.application;

import be.kdg.ipj3.anticorruptionlayer.infrastructure.adapter.GameMessageToPlatformRequestMapper;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.RegistrationRequest;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import org.springframework.stereotype.Service;

@Service
public class GameRegistrationService {

    private final PlatformClient platformClient;
    private final GameMessageToPlatformRequestMapper mapper;

    public GameRegistrationService(PlatformClient platformClient, 
                                   GameMessageToPlatformRequestMapper mapper) {
        this.platformClient = platformClient;
        this.mapper = mapper;
    }

    public void registerGame(GameRegisteredMessage message) {
        RegistrationRequest request = mapper.toRegistrationRequest(message);
        platformClient.registerService(request);
    }
}
