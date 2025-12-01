package be.kdg.ipj3.tictactoe.backend.infrastructure.client;

import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AiMoveResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AiClientMappingTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void mapsValidResponseCorrectly() throws Exception {
        String json = """
        {
          "best_move": [1,2],
          "updated_board": [
            ["X", null, "O"],
            [null, null, null],
            ["O", "X", null]
          ]
        }
        """;

        AiMoveResponse res = mapper.readValue(json, AiMoveResponse.class);

        assertThat(res.bestMove()[0]).isEqualTo(1);
        assertThat(res.bestMove()[1]).isEqualTo(2);
        assertThat(res.updatedBoard()[0][1]).isNull();
        assertThat(res.updatedBoard()[2][2]).isNull();
    }

    @Test
    void mapsNullBoardCellsToNull() throws Exception {
        String json = """
        {
          "best_move": [0,0],
          "updated_board": [
            [null, null, null],
            [null, null, null],
            [null, null, null]
          ]
        }
        """;

        AiMoveResponse res = mapper.readValue(json, AiMoveResponse.class);

        for (int r=0;r<3;r++)
            for (int c=0;c<3;c++)
                assertThat(res.updatedBoard()[r][c]).isNull();
    }
}