package be.kdg.ipj3.chess.backend.application.auth;

import be.kdg.ipj3.chess.backend.domain.exception.InvalidTokenException;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class GameTokenServiceTest {

    private GameTokenService tokenService;
    private static final String TEST_SECRET = "test-secret-key-at-least-32-characters-long-for-hs256";
    private UserId userId;
    private MatchId matchId;

    @BeforeEach
    void setUp() {
        tokenService = new GameTokenService(TEST_SECRET);
        userId = new UserId(UUID.randomUUID());
        matchId = MatchId.create();
    }

    @Test
    void createTicket_withValidParameters_createsTokenSuccessfully() {
        // Act
        String token = tokenService.createTicket(matchId, userId, 3600000);

        // Assert
        assertThat(token).isNotNull().isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts
    }

    @Test
    void createTicket_andValidate_returnsCorrectClaims() {
        // Arrange
        long duration = 3600000;

        // Act
        String token = tokenService.createTicket(matchId, userId, duration);
        GameTokenService.TokenClaims claims = tokenService.validate(token);

        // Assert
        assertThat(claims.userId()).isEqualTo(userId);
        assertThat(claims.matchId()).isEqualTo(matchId);
    }

    @Test
    void createTicket_withDifferentUsers_createsDifferentTokens() {
        // Arrange
        UserId userId2 = new UserId(UUID.randomUUID());

        // Act
        String token1 = tokenService.createTicket(matchId, userId, 3600000);
        String token2 = tokenService.createTicket(matchId, userId2, 3600000);

        // Assert
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    void createTicket_withDifferentMatches_createsDifferentTokens() {
        // Arrange
        MatchId matchId2 = MatchId.create();

        // Act
        String token1 = tokenService.createTicket(matchId, userId, 3600000);
        String token2 = tokenService.createTicket(matchId2, userId, 3600000);

        // Assert
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    void validate_withExpiredToken_throwsInvalidTokenException() {
        // Arrange - Create token with negative duration (already expired)
        String expiredToken = tokenService.createTicket(matchId, userId, -1000);

        // Act & Assert
        assertThatThrownBy(() -> tokenService.validate(expiredToken))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Token has expired");
    }

    @Test
    void validate_withInvalidSignature_throwsInvalidTokenException() {
        // Arrange - Create token with different secret
        GameTokenService otherService = new GameTokenService(
                "different-secret-key-at-least-32-characters-long"
        );
        String token = otherService.createTicket(matchId, userId, 3600000);

        // Act & Assert
        assertThatThrownBy(() -> tokenService.validate(token))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Invalid token signature");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "not.a.token",
            "invalid",
            "",
            "header.payload",
            "too.many.parts.in.token"
    })
    void validate_withMalformedToken_throwsInvalidTokenException(String malformedToken) {
        // Act & Assert
        assertThatThrownBy(() -> tokenService.validate(malformedToken))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessageContaining("token");
    }

    @Test
    void validate_withNullToken_throwsInvalidTokenException() {
        // Act & Assert
        assertThatThrownBy(() -> tokenService.validate(null))
                .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    void validate_withTokenMissingUserIdClaim_throwsInvalidTokenException() {
        // Arrange - Create token without subject (userId)
        var key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes());
        String tokenWithoutUserId = Jwts.builder()
                .claim("matchId", matchId.value().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();

        // Act & Assert
        assertThatThrownBy(() -> tokenService.validate(tokenWithoutUserId))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Missing required claims");
    }

    @Test
    void validate_withTokenMissingMatchIdClaim_throwsInvalidTokenException() {
        // Arrange - Create token without matchId claim
        var key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes());
        String tokenWithoutMatchId = Jwts.builder()
                .subject(userId.value().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();

        // Act & Assert
        assertThatThrownBy(() -> tokenService.validate(tokenWithoutMatchId))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Missing required claims");
    }

    @Test
    void validate_withInvalidUserIdFormat_throwsInvalidTokenException() {
        // Arrange - Create token with invalid UUID
        var key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes());
        String tokenWithInvalidUserId = Jwts.builder()
                .subject("not-a-valid-uuid")
                .claim("matchId", matchId.value().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();

        // Act & Assert
        assertThatThrownBy(() -> tokenService.validate(tokenWithInvalidUserId))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Invalid token format");
    }

    @Test
    void validate_withInvalidMatchIdFormat_throwsInvalidTokenException() {
        // Arrange - Create token with invalid matchId UUID
        var key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes());
        String tokenWithInvalidMatchId = Jwts.builder()
                .subject(userId.value().toString())
                .claim("matchId", "not-a-valid-uuid")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();

        // Act & Assert
        assertThatThrownBy(() -> tokenService.validate(tokenWithInvalidMatchId))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Invalid token format");
    }

    @Test
    void createTicket_withZeroDuration_createsExpiredToken() {
        // Act
        String token = tokenService.createTicket(matchId, userId, 0);

        // Assert
        assertThatThrownBy(() -> tokenService.validate(token))
                .isInstanceOf(InvalidTokenException.class)
                .hasMessage("Token has expired");
    }

    @Test
    void createTicket_withLongDuration_createsValidToken() {
        // Arrange
        long oneDay = 24 * 60 * 60 * 1000L;

        // Act
        String token = tokenService.createTicket(matchId, userId, oneDay);
        GameTokenService.TokenClaims claims = tokenService.validate(token);

        // Assert
        assertThat(claims.userId()).isEqualTo(userId);
        assertThat(claims.matchId()).isEqualTo(matchId);
    }

}