package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class MatchTest {

    @Nested
    @DisplayName("Match start tests")
    class StartTests {

        @Test
        void start_withExactlyTwoDistinctHumanPlayers_succeeds() {
            // Arrange
            var player1 = Player.human(new UserId(UUID.randomUUID()));
            var player2 = Player.human(new UserId(UUID.randomUUID()));
            var matchId = MatchId.create();

            // Act & Assert
            assertThatCode(() -> Match.start(matchId, List.of(player1, player2)))
                    .doesNotThrowAnyException();
        }

        @Test
        void start_withOneHumanAndOneAiPlayer_succeeds() {
            // Arrange
            var humanPlayer = Player.human(new UserId(UUID.randomUUID()));
            var aiPlayer = Player.aiBot(new AiBotId("easy"));
            var matchId = MatchId.create();

            // Act & Assert
            assertThatCode(() -> Match.start(matchId, List.of(humanPlayer, aiPlayer)))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 3, 4})
        void start_withIncorrectNumberOfPlayers_throwsException(int playerCount) {
            // Arrange
            var players = Collections.nCopies(
                    playerCount,
                    Player.human(new UserId(UUID.randomUUID()))
            );
            var matchId = MatchId.create();

            // Act & Assert
            assertThatThrownBy(() -> Match.start(matchId, players))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("A match must have exactly 2 players.");
        }

        @Test
        void start_withEmptyPlayerList_throwsException() {
            // Arrange
            var matchId = MatchId.create();

            // Act & Assert
            assertThatThrownBy(() -> Match.start(matchId, List.of()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("A match must have exactly 2 players.");
        }

        @Test
        void start_withTwoIdenticalPlayers_throwsException() {
            // Arrange
            var player = Player.human(new UserId(UUID.randomUUID()));
            var matchId = MatchId.create();

            // Act & Assert
            assertThatThrownBy(() -> Match.start(matchId, List.of(player, player)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Players must be distinct.");
        }

        @Test
        void start_withTwoAiPlayers_throwsException() {
            // Arrange
            var aiPlayer1 = Player.aiBot(new AiBotId("easy"));
            var aiPlayer2 = Player.aiBot(new AiBotId("hard"));
            var matchId = MatchId.create();

            // Act & Assert
            assertThatThrownBy(() -> Match.start(matchId, List.of(aiPlayer1, aiPlayer2)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("At least one player must be human.");
        }

        @Test
        void start_withSameAiBotTwice_throwsExceptionForDistinctPlayers() {
            // Arrange
            var aiPlayer = Player.aiBot(new AiBotId("easy"));
            var matchId = MatchId.create();

            // Act & Assert
            assertThatThrownBy(() -> Match.start(matchId, List.of(aiPlayer, aiPlayer)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Players must be distinct.");
        }

    }

    @Nested
    @DisplayName("Match make move tests")
    class MakeMoveTests {

    }

}