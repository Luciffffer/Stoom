package be.kdg.ipj3.anticorruptionlayer.infrastructure.adapter;

import be.kdg.ipj3.anticorruptionlayer.application.GamePlatformService;
import be.kdg.ipj3.anticorruptionlayer.domain.game.Game;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.RegistrationRequest;
import org.springframework.stereotype.Component;

@Component
public class PlatformClientAdapter implements GamePlatformService {
    private final PlatformClient platformClient;

    public PlatformClientAdapter(PlatformClient platformClient) {
        this.platformClient = platformClient;
    }

    @Override
    public void register(Game game) {
        RegistrationRequest request = RegistrationRequest.fromDomain(game);
        platformClient.registerService(request);
    }
}
