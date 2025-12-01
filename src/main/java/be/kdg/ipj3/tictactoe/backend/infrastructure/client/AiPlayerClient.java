package be.kdg.ipj3.tictactoe.backend.infrastructure.client;

import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AiMoveRequest;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AiMoveResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ai-player-client", url = "${service.ai.url}")
public interface AiPlayerClient {

    @PostMapping("/games/tic-tac-toe/best-move")
    AiMoveResponse getBestMove(@RequestBody AiMoveRequest request);
}