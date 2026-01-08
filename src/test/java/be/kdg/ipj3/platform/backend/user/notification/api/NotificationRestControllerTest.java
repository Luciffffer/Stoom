package be.kdg.ipj3.platform.backend.user.notification.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.ChatBotClient;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.notification.application.NotificationService;
import be.kdg.ipj3.platform.backend.user.notification.application.dto.NotificationDto;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationType;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "spring.modulith.events.amqp.enabled=false"
})
@AutoConfigureMockMvc
@EnableWireMock(@ConfigureWireMock(port = 0))
class NotificationRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private Storage storage;

    @MockitoBean
    private AuthenticatedUserProvider authenticatedUserProvider;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private ChatBotClient chatbotClient;

    private final UUID testUserId = UUID.fromString("21c3f2fe-5a0e-407a-be8a-d6227ce13d0f");

    @Test
    @WithMockUser
    void shouldReturnNotifications_WhenUserHasNotifications() throws Exception {
        // Arrange
        when(authenticatedUserProvider.getUserId()).thenReturn(testUserId);
        when(notificationService.getNotificationsForUser(new UserId(testUserId)))
                .thenReturn(List.of(
                        createNotificationDto("n1", NotificationType.FRIEND_REQUEST, "Friend Request", false),
                        createNotificationDto("n2", NotificationType.ACHIEVEMENT, "Achievement Unlocked", true)));

        // Act & Assert
        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("FRIEND_REQUEST"))
                .andExpect(jsonPath("$[1].type").value("ACHIEVEMENT"));
    }

    @Test
    @WithMockUser
    void shouldReturnEmptyList_WhenUserHasNoNotifications() throws Exception {
        // Arrange
        when(authenticatedUserProvider.getUserId()).thenReturn(testUserId);
        when(notificationService.getNotificationsForUser(new UserId(testUserId)))
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser
    void shouldReturnUnreadCount() throws Exception {
        // Arrange
        when(authenticatedUserProvider.getUserId()).thenReturn(testUserId);
        when(notificationService.getUnreadCount(new UserId(testUserId)))
                .thenReturn(5L);

        // Act & Assert
        mockMvc.perform(get("/api/notifications/unread/count"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.count").value(5));
    }

    @Test
    @WithMockUser
    void shouldReturnZeroUnreadCount_WhenAllRead() throws Exception {
        // Arrange
        when(authenticatedUserProvider.getUserId()).thenReturn(testUserId);
        when(notificationService.getUnreadCount(new UserId(testUserId)))
                .thenReturn(0L);

        // Act & Assert
        mockMvc.perform(get("/api/notifications/unread/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }

    @Test
    @WithMockUser
    void shouldMarkNotificationAsRead() throws Exception {
        // Arrange
        UUID notificationId = UUID.randomUUID();
        when(authenticatedUserProvider.getUserId()).thenReturn(testUserId);
        when(notificationService.markAsRead(
                new be.kdg.ipj3.platform.backend.user.notification.domain.NotificationId(notificationId),
                new UserId(testUserId)))
                .thenReturn(createNotificationDto(notificationId.toString(), NotificationType.FRIEND_REQUEST, "Title",
                        true));

        // Act & Assert
        mockMvc.perform(patch("/api/notifications/" + notificationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"read\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));
    }

    @Test
    @WithMockUser
    void shouldReturnBadRequest_WhenReadIsFalse() throws Exception {
        // Arrange
        UUID notificationId = UUID.randomUUID();
        when(authenticatedUserProvider.getUserId()).thenReturn(testUserId);

        // Act & Assert - currently only supporting mark as read
        mockMvc.perform(patch("/api/notifications/" + notificationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"read\": false}"))
                .andExpect(status().isBadRequest());
    }

    private NotificationDto createNotificationDto(String id, NotificationType type, String title, boolean read) {
        return new NotificationDto(
                UUID.fromString(id.length() == 36 ? id
                        : "00000000-0000-0000-0000-" + String.format("%012d", id.hashCode() & 0xFFFFFFFFL)),
                testUserId,
                type,
                title,
                "Test message",
                null,
                LocalDateTime.now(),
                read,
                null,
                null);
    }
}
