package be.kdg.ipj3.platform.backend.communication.chat.application.events;

import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;

public record AiChatMessageCreatedEvent(Message message) {
}
