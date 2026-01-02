package be.kdg.ipj3.anticorruptionlayer.web.api.match;

import be.kdg.ipj3.anticorruptionlayer.config.TestContainersConfig;
import be.kdg.ipj3.anticorruptionlayer.domain.match.Match;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchRepository;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.GameServerClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto.ExternalRegistrationRequestResponse;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.PlatformClient;
import be.kdg.ipj3.anticorruptionlayer.web.api.match.dto.GameTicketRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "service.platform.registration.required=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestContainersConfig.class)
class MatchRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PlatformClient platformClient;

    @MockitoBean
    private GameServerClient gameServerClient;

    @BeforeEach
    void setUp() {
        when(gameServerClient.registerService(any(), any()))
                .thenReturn(new ExternalRegistrationRequestResponse("success", "OK", null));
    }

    @Test
    @WithMockUser(roles = "platform")
    void shouldSuccessfullyGenerateAGameTicket() throws Exception {
        // Arrange
        UUID matchIdUuid = UUID.randomUUID();
        UUID userIdUuid = UUID.randomUUID();
        MatchId matchId = new MatchId(matchIdUuid);
        UserId userId = new UserId(userIdUuid);
        
        Match match = Match.start(matchId, List.of(userId));
        matchRepository.save(match);

        GameTicketRequest request = new GameTicketRequest(userIdUuid);

        // Act & Assert
        mockMvc.perform(post("/api/matches/{matchId}/ticket", matchIdUuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticket").value(matchIdUuid.toString()));
    }

    @Test
    @WithMockUser(roles = "platform")
    void shouldRejectTicketForAnUnknownMatch() throws Exception {
        // Arrange
        UUID matchIdUuid = UUID.randomUUID();
        UUID userIdUuid = UUID.randomUUID();
        GameTicketRequest request = new GameTicketRequest(userIdUuid);

        // Act & Assert
        mockMvc.perform(post("/api/matches/{matchId}/ticket", matchIdUuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "platform")
    void shouldRejectTicketForAPlayerNotInTheMatch() throws Exception {
        // Arrange
        UUID matchIdUuid = UUID.randomUUID();
        UUID userIdUuid = UUID.randomUUID(); // Player in match
        UUID otherUserIdUuid = UUID.randomUUID(); // Player NOT in match
        
        MatchId matchId = new MatchId(matchIdUuid);
        UserId userId = new UserId(userIdUuid);
        
        Match match = Match.start(matchId, List.of(userId));
        matchRepository.save(match);

        GameTicketRequest request = new GameTicketRequest(otherUserIdUuid);

        // Act & Assert
        mockMvc.perform(post("/api/matches/{matchId}/ticket", matchIdUuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}
