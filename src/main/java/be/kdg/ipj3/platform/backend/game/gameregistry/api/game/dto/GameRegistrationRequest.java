package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GameRegistrationRequest(
        @NotNull(message = "Instance ID must be provided")
        UUID instanceId,

        @NotNull(message = "Game specs must be provided")
        @Valid
        GameSpecsDto gameSpecs,

        @NotBlank(message = "Host must not be blank")
        String host,

        @NotNull(message = "Port must be provided")
        @Min(0)
        int port
) { }
