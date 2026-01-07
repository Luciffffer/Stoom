package be.kdg.ipj3.chess.backend.web.api.user;

import be.kdg.ipj3.chess.backend.application.user.UserService;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.web.api.user.dto.LeaderboardResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private static final Logger log = LoggerFactory.getLogger(UserRestController.class);

    private final UserService users;

    public UserRestController(
            final UserService users
    ) {
        this.users = users;
    }

    @GetMapping("/leaderboard")
    @PreAuthorize("hasRole('platform')")
    public ResponseEntity<LeaderboardResponse> getLeaderboard(
        @RequestParam(name = "limit", required = false, defaultValue = "10") long limit,
        @RequestParam(name = "offset", required = false, defaultValue = "0") long offset,
        @RequestParam(name = "userId", required = false) UUID userId
    ) {
        log.info("Retrieving user leaderboard");

        var requestingUserId = userId != null ? new UserId(userId) : null;

        var leaderboard = users.getLeaderboard(
                limit,
                offset,
                requestingUserId
        );

        log.info(leaderboard.toString());

        return ResponseEntity.ok(LeaderboardResponse.fromQuery(leaderboard));
    }

}
