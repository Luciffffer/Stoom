package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto;

public record ExternalRegistrationRequestResponse(
        String status,
        String message,
        String data
) {
}
