package be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto;

import java.util.List;

public record GameSpecsDto (
        String title,
        String description,
        String publisher,
        String category,
        int playerCount,
        String coverImageUrl,
        String bannerImageUrl,
        List<String> screenshotUrls
) { }
