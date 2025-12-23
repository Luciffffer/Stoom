package be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FileUploadResponseDto(
        boolean success,
        String code,
        String message,
        DataDto data
) {

    public record DataDto(
            String filename,
            @JsonProperty("document_id")
            String documentId,
            @JsonProperty("chunks_indexed")
            int chunksIndexed
    ) {}
}
