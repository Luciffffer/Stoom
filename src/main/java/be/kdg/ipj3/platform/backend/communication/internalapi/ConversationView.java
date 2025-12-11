package be.kdg.ipj3.platform.backend.communication.internalapi;

import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ConversationView(
        ConversationId id,
        List<UUID> participants, // TODO make public userId for all packages!, to refactor before merge!
        ConversationTypeView type,
        LocalDateTime created
) { }
