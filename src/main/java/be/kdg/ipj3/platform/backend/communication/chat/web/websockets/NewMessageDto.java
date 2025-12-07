package be.kdg.ipj3.platform.backend.communication.chat.web.websockets;

import java.util.UUID;

public record NewMessageDto(UUID senderId, String content) {
}
