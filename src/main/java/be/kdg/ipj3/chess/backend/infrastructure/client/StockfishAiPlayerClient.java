package be.kdg.ipj3.chess.backend.infrastructure.client;

import be.kdg.ipj3.chess.backend.infrastructure.client.dto.StockfishRequest;
import be.kdg.ipj3.chess.backend.infrastructure.client.dto.StockfishResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "stockfishAiPlayerClient", url = "${service.stockfish.url}")
public interface StockfishAiPlayerClient {

    @PostMapping("/v1")
    StockfishResponse getBestMove(@RequestBody StockfishRequest request);

}
