package be.kdg.ipj3.chess.backend.application.auth;

import be.kdg.ipj3.chess.backend.domain.exception.InvalidTokenException;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class GameTicketService {

    private final SecretKey key;

    public GameTicketService(@Value("${service.jwt.secret}") String jwtSecret) {
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    public String createTicket(
            final MatchId matchId,
            final UserId userId,
            final long durationMillis
    ) {
        return Jwts.builder()
                .subject(userId.value().toString())
                .claim("matchId", matchId.value().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + durationMillis))
                .signWith(key)
                .compact();
    }

    public TokenClaims validate(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String userIdString = claims.getSubject();
            String matchIdString = claims.get("matchId", String.class);

            if (userIdString == null || matchIdString == null) {
                throw new InvalidTokenException("Missing required claims");
            }

            var userId = new UserId(UUID.fromString(userIdString));
            var matchId = new MatchId(UUID.fromString(matchIdString));

            return new TokenClaims(userId, matchId);
        } catch (ExpiredJwtException e) {
            throw new InvalidTokenException("Token has expired");
        } catch (SignatureException e) {
            throw new InvalidTokenException("Invalid token signature");
        } catch (MalformedJwtException e) {
            throw new InvalidTokenException("Malformed token");
        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid token format");
        }
    }

    public record TokenClaims(
            UserId userId,
            MatchId matchId
    ) { }

}
