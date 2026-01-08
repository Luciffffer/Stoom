package be.kdg.ipj3.platform.backend.game.library.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.ChatBotClient;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameSpecsDto;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.game.library.application.LibraryQueryService;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "spring.modulith.events.amqp.enabled=false"
})
@AutoConfigureMockMvc
@EnableWireMock(
        @ConfigureWireMock(port = 8100)
)
class LibraryRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Storage storage;

    @MockitoBean
    private AuthenticatedUserProvider authenticatedUserProvider;

    @MockitoBean
    private LibraryQueryService libraryQueryService;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private ChatBotClient chatbotClient;

    private final UUID testUserId = UUID.randomUUID();

    @Test
    @WithMockUser
    void shouldReturnMultipleGames_WhenSearchingLibrary() throws Exception {
        // Arrange
        mockUserLibrary(List.of(
                createGameDto("chess", "Chess"),
                createGameDto("checkers", "Checkers")
        ));

        // Act
        var resultActions = mockMvc.perform(get("/api/library/games?query=ch"));

        // Assert
        resultActions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("chess"))
                .andExpect(jsonPath("$[1].id").value("checkers"));
    }

    @Test
    @WithMockUser
    void shouldReturnOneGame_WhenSearchingLibrary() throws Exception {
        // Arrange
        mockUserLibrary(List.of(createGameDto("chess", "Chess")));

        // Act
        var resultActions = mockMvc.perform(get("/api/library/games?query=ches"));

        // Assert
        resultActions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("chess"));
    }

    @Test
    @WithMockUser
    void shouldReturnGames_WhenFilteringByCategory() throws Exception {
        // Arrange
        mockUserLibrary(List.of(
                createGameDto("chess", "Chess"),
                createGameDto("checkers", "Checkers")
        ));

        // Act
        var resultActions = mockMvc.perform(get("/api/library/games?category=strategy"));

        // Assert
        resultActions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    void shouldReturnEmptyList_WhenNoGamesMatch() throws Exception {
        // Arrange
        mockUserLibrary(List.of());

        // Act
        var resultActions = mockMvc.perform(get("/api/library/games?category=adventure"));

        // Assert
        resultActions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser
    void shouldHandleSortParameter() throws Exception {
        // Arrange
        mockUserLibrary(List.of(createGameDto("chess", "Chess")));

        // Act
        var resultActions = mockMvc.perform(get("/api/library/games?sort=OLDEST"));

        // Assert
        resultActions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @WithMockUser
    void shouldHandleFavouriteCategoryParameter() throws Exception {
        // Arrange
        mockUserLibrary(List.of(createGameDto("chess", "Chess")));

        // Act
        var resultActions = mockMvc.perform(get("/api/library/games?favouriteCategory=true"));

        // Assert
        resultActions.andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }


    private void mockUserLibrary(List<GameDto> games) {
        when(authenticatedUserProvider.getUserId()).thenReturn(testUserId);
        when(libraryQueryService.getUserLibrary(any(UserId.class), any()))
                .thenReturn(games);
    }

    private GameDto createGameDto(String id, String name) {
        GameSpecsDto gameSpecs = new GameSpecsDto(
                name,
                "Description",
                "Game Studios",
                List.of("strategy"),
                4,
                "cover.png",
                "banner.png",
                List.of("screenshot1.png"),
                BigDecimal.valueOf(9.99)
        );

        return new GameDto(
                id,
                1,
                gameSpecs,
                List.of(),
                List.of(),
                true,
                MultiplayerType.ONLINE,
                java.time.LocalDateTime.now(),
                "http://localhost:8080/mount",
                false,
                false,
                false
        );
    }
}