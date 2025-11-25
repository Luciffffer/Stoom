package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.config.TestContainersConfig;
import be.kdg.ipj3.platform.backend.config.TestSecurityConfig;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameRegistrationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameSpecsDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.DbGameRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Import({TestContainersConfig.class, TestSecurityConfig.class})
@AutoConfigureMockMvc
class GameRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DbGameRepository gameRepository;

    @Test
    void shouldRegisterGameSuccessfully() throws Exception {
        // Given
        var request = new GameRegistrationRequest(
                "chess",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                1,
                new GameSpecsDto(
                        "Chess",
                        "Classic Chess game",
                        "Board Games Inc.",
                        "Strategy"
                )
        );

        // When & Then
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.gameId").value("chess"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.gameSpecs.title").value("Chess"));

        // Verify game is persisted
        var game = gameRepository.findById(new GameId("chess"));
        assertTrue(game.isPresent());
        assertEquals(1, game.get().getVersion());
        assertEquals("Chess", game.get().getGameInformation().title());
    }

    @Test
    void shouldReturnIdempotentResponseWhenGameRegistersTwice() throws Exception {
        // Given - First registration
        var request = new GameRegistrationRequest(
                "chess2",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                1,
                new GameSpecsDto(
                        "Chess",
                        "Classic Chess game",
                        "Board Games Inc.",
                        "Strategy"
                )
        );

        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        long initialCount = gameRepository.count();

        // When - Second registration (idempotent)
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.gameId").value("chess2"))
                .andExpect(jsonPath("$.version").value(1));

        // Then - No new game created
        assertEquals(gameRepository.count(), initialCount);
    }

    @Test
    void shouldReturnForbiddenWhenNoGameRole() throws Exception {
        // Given
        var request = new GameRegistrationRequest(
                "checkers",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                1,
                new GameSpecsDto(
                        "Checkers",
                        "Classic Checkers game",
                        "Board Games Inc.",
                        "Strategy"
                )
        );

        // When & Then
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()) // No ROLE_game authority
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}