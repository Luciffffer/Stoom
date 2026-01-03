package be.kdg.ipj3.platform.backend.communication.chat.application.events;

import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;

public class AiChatMessageCreatedEvent {
    private final Message message;

    public AiChatMessageCreatedEvent(Message message) {
        this.message = message;
    }

    public Message getMessage() {
        return message;
    }
}
