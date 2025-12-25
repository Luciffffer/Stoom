package be.kdg.ipj3.platform.backend.communication.chatbot.application;

import static org.junit.jupiter.api.Assertions.*;

import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.communication.chat.application.events.AiChatMessageCreatedEvent;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessageDto;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ChatBotEventListenerTest {

    @Mock
    private ChatBotService chatBotService;

    @Mock
    private WebSocketMessagePublisher messagePublisher;

    @InjectMocks
    private ChatBotEventListener sut;

    private ConversationId conversationId;
    private Message message;

    @BeforeEach
    void setUp() {
        conversationId = ConversationId.create();
        message = org.mockito.Mockito.mock(Message.class);

        given(message.getConversationId()).willReturn(conversationId);
        given(message.getContent()).willReturn("Hello bot");
    }

    @Test
    void shouldSendMessageToChatBotAndPublishReply() {
        // Arrange
        given(chatBotService.sendMessage("Hello bot"))
                .willReturn("Hello human");

        AiChatMessageCreatedEvent event =
                new AiChatMessageCreatedEvent(message);

        // Act
        sut.handleAiChatMessageCreated(event);

        // Assert
        verify(chatBotService).sendMessage("Hello bot");
        verify(messagePublisher).publish(
                eq(WebSocketTopics.conversation(conversationId.id())),
                any(MessageDto.class)
        );
    }

    @Test
    void shouldPublishFallbackMessageWhenChatBotFails() {
        // Arrange
        given(chatBotService.sendMessage("Hello bot"))
                .willThrow(new RuntimeException("ChatBot down"));

        AiChatMessageCreatedEvent event =
                new AiChatMessageCreatedEvent(message);

        // Act
        sut.handleAiChatMessageCreated(event);

        // Assert
        verify(messagePublisher).publish(
                eq(WebSocketTopics.conversation(conversationId.id())),
                argThat((MessageDto dto) -> dto.content().contains("Sorry"))
        );

    }
}