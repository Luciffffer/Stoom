package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignmentRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.DbGameRepository;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "spring.modulith.events.amqp.enabled=false"
})
@AutoConfigureMockMvc
@Transactional
class UserAchievementRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DbGameRepository gameRepository;

    @Autowired
    private AchievementAssignmentRepository achievementAssignmentRepository;

    @MockitoBean
    private Storage storage;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private OAuth2AuthorizedClientService authorizedClientService;

    @MockitoBean
    private UserApi userApi;

    private Game testGame;
    private UserId testUserId;

    @BeforeEach
    void setup() {
        testUserId = UserId.create();

        testGame = new Game(
                new GameId("tictactoe"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Tic Tac Toe",
                        "Classic game",
                        "Test Studios",
                        2,
                        new GameInformation.ImageAssets(
                                "path/to/cover.png",
                                "path/to/banner.png",
                                List.of("path/to/screen.png")),
                        new HashSet<>(Set.of(new Category("Strategy"))),
                        new Money(BigDecimal.ZERO),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(List.of(
                        new Achievement(
                                new AchievementId("first-win"),
                                "First Win",
                                "Win your first game",
                                "path/to/first-win.png"),
                        new Achievement(
                                new AchievementId("rookie"),
                                "Rookie",
                                "Play 10 games",
                                "path/to/rookie.png"))),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false);
        gameRepository.save(testGame);
    }

    @AfterEach
    void tearDown() {
        achievementAssignmentRepository.deleteByUserId(testUserId);
        gameRepository.delete(testGame);
    }

    @Test
    void shouldReturnUserAchievementsWithDetails() throws Exception {
        // Given
        LocalDateTime unlockedAt = LocalDateTime.of(2025, 11, 29, 10, 30);
        AchievementAssignment assignment = new AchievementAssignment(
                new AchievementId("first-win"),
                new GameId("tictactoe"),
                testUserId,
                unlockedAt);
        achievementAssignmentRepository.save(assignment);

        // When & Then
        mockMvc.perform(get("/api/users/{userId}/achievements", testUserId.id())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].achievementId").value("first-win"))
                .andExpect(jsonPath("$[0].gameId").value("tictactoe"))
                .andExpect(jsonPath("$[0].name").value("First Win"))
                .andExpect(jsonPath("$[0].description").value("Win your first game"))
                .andExpect(jsonPath("$[0].iconPath").exists())
                .andExpect(jsonPath("$[0].unlockedAt").exists());
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoAchievements() throws Exception {
        // Given
        UserId userWithNoAchievements = UserId.create();

        // When & Then
        mockMvc.perform(get("/api/users/{userId}/achievements", userWithNoAchievements.id())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnMultipleAchievementsForUser() throws Exception {
        // Given
        LocalDateTime unlockedAt1 = LocalDateTime.of(2025, 11, 29, 10, 30);
        LocalDateTime unlockedAt2 = LocalDateTime.of(2025, 11, 30, 15, 45);

        achievementAssignmentRepository.save(new AchievementAssignment(
                new AchievementId("first-win"),
                new GameId("tictactoe"),
                testUserId,
                unlockedAt1));
        achievementAssignmentRepository.save(new AchievementAssignment(
                new AchievementId("rookie"),
                new GameId("tictactoe"),
                testUserId,
                unlockedAt2));

        // When & Then
        mockMvc.perform(get("/api/users/{userId}/achievements", testUserId.id())
                        .with(SecurityMockMvcRequestPostProcessors.jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
