package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.application.applicationevents.AchievementUnlockedEvent;
import be.kdg.ipj3.anticorruptionlayer.config.TestContainersConfig;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.*;
import be.kdg.ipj3.anticorruptionlayer.domain.match.Match;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchRepository;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.GameServerClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto.ExternalRegistrationRequestResponse;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.AchievementAcquiredMessage;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.publisher.RabbitMQGameEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "service.platform.registration.gameId=00000000-0000-0000-0000-000000000123",
        "service.platform.registration.required=false"
})
@ActiveProfiles("test")
@Import(TestContainersConfig.class)
public class AchievementIntegrationTest {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private GameRegistrationRepository gameRegistrationRepository;

    @MockitoBean
    private RabbitMQGameEventPublisher gameEventPublisher;

    @MockitoBean
    private PlatformClient platformClient;

    @MockitoBean
    private GameServerClient gameServerClient;

    @BeforeEach
    void setUp() {
        when(gameServerClient.registerService(any(), any()))
                .thenReturn(new ExternalRegistrationRequestResponse("success", "OK", null));

        if (gameRegistrationRepository.count() == 0) {
            var gameId = new GameRegistrationId(UUID.randomUUID());
            var achievements = List.of(
                    new Achievement(new AchievementId("FIRST_BLOOD"), "First Blood", "Desc", "icon"),
                    new Achievement(new AchievementId("SPEEDY_VICTORY"), "Speedy Victory", "Desc", "icon")
            );
            gameRegistrationRepository.save(new GameRegistration(gameId, achievements, new Timestamp(System.currentTimeMillis()), "pic"));
        }
    }

    @Test
    void shouldForwardAchievementToPlatformWhenReceivedFromGameServer() {
        // Arrange
        UUID matchUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();
        MatchId matchId = new MatchId(matchUuid);
        UserId userId = new UserId(playerUuid);
        String achievementCode = "FIRST_BLOOD";
        
        Match match = Match.start(matchId, List.of(userId));
        matchRepository.save(match);

        AchievementAcquiredMessage incomingMessage = new AchievementAcquiredMessage(
                matchUuid,
                playerUuid,
                "Player One",
                achievementCode,
                "Capture your opponent's first piece",
                "ACHIEVEMENT_ACQUIRED",
                new Timestamp(System.currentTimeMillis())
        );

        // Act
        rabbitTemplate.convertAndSend(
                RabbitMQConstants.GAME_EXCHANGE_NAME,
                RabbitMQConstants.ACHIEVEMENT_ACQUIRED,
                incomingMessage
        );

        // Assert
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            ArgumentCaptor<AchievementUnlockedEvent> captor = ArgumentCaptor.forClass(AchievementUnlockedEvent.class);
            verify(gameEventPublisher, atLeastOnce()).onAchievementUnlockedEvent(captor.capture());
            
            AchievementUnlockedEvent event = captor.getValue();
            assertEquals(achievementCode, event.achievementId().value());
            assertEquals(playerUuid, event.userId().value());
        });
    }

    @Test
    void shouldForwardAchievementWhenMatchIsFinished() {
        // Arrange
        UUID matchUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();
        UUID otherPlayerUuid = UUID.randomUUID();
        MatchId matchId = new MatchId(matchUuid);
        UserId userId = new UserId(playerUuid);
        UserId otherUserId = new UserId(otherPlayerUuid);
        String achievementCode = "SPEEDY_VICTORY";

        Match match = Match.start(matchId, List.of(userId, otherUserId));
        match.updatePlayers(userId, otherUserId);
        match.win(userId);
        matchRepository.save(match);

        AchievementAcquiredMessage incomingMessage = new AchievementAcquiredMessage(
                matchUuid,
                playerUuid,
                "Player One",
                achievementCode,
                "Win in under 20 moves",
                "ACHIEVEMENT_ACQUIRED",
                new Timestamp(System.currentTimeMillis())
        );

        // Act
        rabbitTemplate.convertAndSend(
                RabbitMQConstants.GAME_EXCHANGE_NAME,
                RabbitMQConstants.ACHIEVEMENT_ACQUIRED,
                incomingMessage
        );

        // Assert
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            ArgumentCaptor<AchievementUnlockedEvent> captor = ArgumentCaptor.forClass(AchievementUnlockedEvent.class);
            verify(gameEventPublisher, atLeastOnce()).onAchievementUnlockedEvent(captor.capture());

            AchievementUnlockedEvent event = captor.getValue();
            assertEquals(achievementCode, event.achievementId().value());
            assertEquals(playerUuid, event.userId().value());
        });
    }

    @Test
    void shouldNotForwardAchievementWhenPlayerIsNotInMatch() {
        // Arrange
        UUID matchUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID(); // Player not in the match
        MatchId matchId = new MatchId(matchUuid);
        
        // Match exists but has a different player
        Match match = Match.start(matchId, List.of(new UserId(UUID.randomUUID())));
        matchRepository.save(match);

        AchievementAcquiredMessage incomingMessage = new AchievementAcquiredMessage(
                matchUuid,
                playerUuid,
                "Straggler",
                "FIRST_BLOOD",
                "Capture your opponent's first piece",
                "ACHIEVEMENT_ACQUIRED",
                new Timestamp(System.currentTimeMillis())
        );

        // Act
        rabbitTemplate.convertAndSend(
                RabbitMQConstants.GAME_EXCHANGE_NAME,
                RabbitMQConstants.ACHIEVEMENT_ACQUIRED,
                incomingMessage
        );

        // Assert
        // We wait a bit to ensure nothing was sent
        await().atMost(2, TimeUnit.SECONDS).during(1, TimeUnit.SECONDS).untilAsserted(() -> {
            verify(gameEventPublisher, never()).onAchievementUnlockedEvent(any());
        });
    }
}