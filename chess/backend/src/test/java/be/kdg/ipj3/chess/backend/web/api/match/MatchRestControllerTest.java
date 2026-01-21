package be.kdg.ipj3.chess.backend.web.api.match;

import be.kdg.ipj3.chess.backend.application.auth.GameTicketService;
import be.kdg.ipj3.chess.backend.application.match.MatchQueryService;
import be.kdg.ipj3.chess.backend.application.match.MatchService;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MatchRestController.class)
@EnableMethodSecurity
public class MatchRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameTicketService gameTicketService;

    @MockitoBean
    private MatchService matchService;

    @MockitoBean
    private MatchQueryService matchQueryService;

    @Test
    public void generateGameTicket_shouldReturnValidToken_whenMatchAndUserAreValid() throws Exception {
        // Given
        UUID matchId = UUID.fromString("00000000-0000-0000-0000-000000000123");
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000042");
        String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";

        when(matchService.generateGameTicket(
                new MatchId(matchId),
                new UserId(userId)
        )).thenReturn(expectedToken);

        // When & Then
        mockMvc.perform(post("/api/matches/{matchId}/ticket", matchId)
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_platform")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s"
                                }
                                """.formatted(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticket").value(expectedToken));

        verify(matchService).generateGameTicket(
                new MatchId(matchId),
                new UserId(userId)
        );
    }

    @Test
    public void generateGameTicket_shouldReturnError_whenMatchDoesNotExistOrUserNotPartOfMatch() throws Exception {
        // Given
        UUID matchId = UUID.fromString("00000000-0000-0000-0000-000000000999");
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000999");

        when(matchService.generateGameTicket(
                new MatchId(matchId),
                new UserId(userId)
        )).thenThrow(new IllegalArgumentException("Match not found or user not part of match"));

        // When & Then
        mockMvc.perform(post("/api/matches/{matchId}/ticket", matchId)
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_platform")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s"
                                }
                                """.formatted(userId)))
                .andExpect(status().isBadRequest());

        verify(matchService).generateGameTicket(
                new MatchId(matchId),
                new UserId(userId)
        );
    }

    @Test
    public void generateGameTicket_shouldReturnForbidden_whenUserLacksPlatformRole() throws Exception {
        // Given
        UUID matchId = UUID.fromString("00000000-0000-0000-0000-000000000123");
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000042");

        // When & Then
        mockMvc.perform(post("/api/matches/{matchId}/ticket", matchId)
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s"
                                }
                                """.formatted(userId)))
                .andExpect(status().isForbidden());
    }

}