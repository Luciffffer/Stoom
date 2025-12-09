package be.kdg.ipj3.platform.backend.communication.chat.web.api;


import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageRepository;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessageDto;
import be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos.MessagesResponseDto;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "spring.modulith.events.amqp.enabled=false"
})
@AutoConfigureMockMvc
@EnableWireMock(
        @ConfigureWireMock(
                port = 8089
        )
)
class ConversationRestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;


    @MockitoBean
    private Storage storage;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private OAuth2AuthorizedClientService authorizedClientService;

    private final String wiremockBaseUrl = "http://localhost:8089";

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private MessageRepository messageRepository;

    private UserId userA;
    private UserId userB;
    private UserId userC;
    private Conversation conversation;

    @BeforeEach
    void setup() {
        // Create test users
        userA = UserId.create();
        userB = UserId.create();
        userC = UserId.create();

        // Create conversation
        conversation = Conversation.createDirectMessage(userA, userB);
        conversationRepository.save(conversation);

        LocalDateTime now = LocalDateTime.now();

        // Insert messages
        // 1 -> oldest
        // 10 -> newest
        for (int i = 1; i <= 10; i++) {
            Message message = new Message(
                    MessageId.create(),
                    conversation.getId(),
                    userA,
                    "Message " + i,
                    now.minusMinutes(10 - i)
            );
            messageRepository.save(message);
        }
    }

    @Nested
    class GetMessagesTests {

        @Test
        void shouldFetchLatestMessagesWithLimit() throws Exception {
            // Arrange
            String url = "/api/conversations/" + conversation.getId().id() + "/messages?limit=5";

            // Act
            String response = mockMvc.perform(get(url)
                            .with(jwt().jwt(j -> j.claim("sub", userA.id().toString()))))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            // Deserialize
            MessagesResponseDto responseDto = objectMapper.readValue(response, MessagesResponseDto.class);

            // Assert messages
            List<MessageDto> messages = responseDto.messages();
            assertThat(messages).hasSize(5);
            assertThat(messages.get(0).content()).isEqualTo("Message 6");
            assertThat(messages.get(4).content()).isEqualTo("Message 10");

            // Assert hasMore & nextCursor
            assertThat(responseDto.hasMore()).isTrue();
            assertThat(responseDto.nextCursor()).isEqualTo(messages.get(0).id());
        }

        @Test
        void shouldFetchOlderMessagesUsingCursor() throws Exception {
            // Arrange
            Message cursorMessage = messageRepository.findByConversationId(conversation.getId()).get(5);
            String url = "/api/conversations/" + conversation.getId().id() + "/messages" +
                    "?beforeMessageId=" + cursorMessage.getId().id() + "&limit=3";

            // Act
            String response = mockMvc.perform(get(url)
                            .with(jwt().jwt(j -> j.claim("sub", userA.id().toString()))))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            MessagesResponseDto responseDto = objectMapper.readValue(response, MessagesResponseDto.class);
            List<MessageDto> messages = responseDto.messages();

            // Assert messages
            assertThat(messages).hasSize(3);
            assertThat(messages.get(0).content()).isEqualTo("Message 3");
            assertThat(messages.get(2).content()).isEqualTo("Message 5");

            // Assert hasMore & nextCursor
            assertThat(responseDto.hasMore()).isTrue();
            assertThat(responseDto.nextCursor()).isEqualTo(messages.get(0).id());
        }

        @Test
        void shouldFetchOlderMessagesUsingCursorWhenLastBatch() throws Exception {
            // Arrange
            Message cursorMessage = messageRepository.findByConversationId(conversation.getId()).get(2);
            String url = "/api/conversations/" + conversation.getId().id() + "/messages" +
                    "?beforeMessageId=" + cursorMessage.getId().id() + "&limit=5";

            // Act
            String response = mockMvc.perform(get(url)
                            .with(jwt().jwt(j -> j.claim("sub", userA.id().toString()))))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            MessagesResponseDto responseDto = objectMapper.readValue(response, MessagesResponseDto.class);
            List<MessageDto> messages = responseDto.messages();

            // Assert messages
            assertThat(messages).hasSize(2);
            assertThat(messages.get(0).content()).isEqualTo("Message 1");
            assertThat(messages.get(1).content()).isEqualTo("Message 2");

            // Assert hasMore & nextCursor
            assertThat(responseDto.hasMore()).isFalse(); // last batch, no older messages
            assertThat(responseDto.nextCursor()).isEqualTo(messages.get(0).id());
        }



        @Test
        void shouldReturnForbiddenForUserNotInConversation() throws Exception {
            // Arrange
            String url = "/api/conversations/" + conversation.getId().id() + "/messages";

            // Act & Assert
            mockMvc.perform(get(url)
                            .with(jwt().jwt(j -> j.claim("sub", userC.id().toString()))))
                    .andExpect(status().isForbidden());
        }

        @Test
        void shouldReturnEmptyListWhenConversationHasNoMessages() throws Exception {
            // Arrange
            Conversation emptyConversation = Conversation.createDirectMessage(userA, userC);
            conversationRepository.save(emptyConversation);
            String url = "/api/conversations/" + emptyConversation.getId().id() + "/messages";

            // Act
            String response = mockMvc.perform(get(url)
                            .with(jwt().jwt(j -> j.claim("sub", userA.id().toString()))))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            MessagesResponseDto responseDto = objectMapper.readValue(response, MessagesResponseDto.class);

            // Assert
            assertThat(responseDto.messages()).isEmpty();
            assertThat(responseDto.hasMore()).isFalse();
            assertThat(responseDto.nextCursor()).isNull();

        }


        @Test
        void shouldValidateLimitParameter() throws Exception {
            // Arrange
            String urlZero = "/api/conversations/" + conversation.getId().id() + "/messages?limit=0";
            String urlTooHigh = "/api/conversations/" + conversation.getId().id() + "/messages?limit=101";

            // Act & Assert
            mockMvc.perform(get(urlZero)
                            .with(jwt().jwt(j -> j.claim("sub", userA.id().toString()))))
                    .andExpect(status().isBadRequest());

            mockMvc.perform(get(urlTooHigh)
                            .with(jwt().jwt(j -> j.claim("sub", userA.id().toString()))))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void shouldReturnEmptyListForCursorAtOldestMessage() throws Exception {
            // Arrange
            Message oldestMessage = messageRepository.findByConversationId(conversation.getId()).get(0);
            String url = "/api/conversations/" + conversation.getId().id() + "/messages?beforeMessageId=" + oldestMessage.getId().id();

            // Act
            String response = mockMvc.perform(get(url)
                            .with(jwt().jwt(j -> j.claim("sub", userA.id().toString()))))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            MessagesResponseDto responseDto = objectMapper.readValue(response, MessagesResponseDto.class);

            // Assert
            assertThat(responseDto.messages()).isEmpty();
            assertThat(responseDto.hasMore()).isFalse();
            assertThat(responseDto.nextCursor()).isNull();
        }
    }
}
