package be.kdg.ipj3.platform.backend.user.profile.api.web;

import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.EditUserDto;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.UserDto;
import be.kdg.ipj3.platform.backend.user.profile.domain.*;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserRestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private Storage storage;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private OAuth2AuthorizedClientService authorizedClientService;

    private UserId userId;
    private User user;

    @BeforeEach
    void setup() {
        userId = UserId.create();
        user = User.create(
                userId,
                new Email("test@kdg.be"),
                new Username("testuser"),
                new Name("Test", "User"),
                100
        );
        userRepository.save(user);
    }

    @Test
    void shouldGetDefaultNotificationPreferences() throws Exception {
        // Arrange
        String url = "/api/users/" + userId.id();

        // Act
        String response = mockMvc.perform(get(url)
                        .with(jwt().jwt(j -> j.claim("sub", userId.id().toString()))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto userDto = objectMapper.readValue(response, UserDto.class);

        // Assert (Defaults are TRUE, TRUE in our implementation)
        assertThat(userDto.inAppNotificationsEnabled()).isTrue();
        assertThat(userDto.emailNotificationsEnabled()).isTrue();
    }

    @Test
    void shouldUpdateNotificationPreferences() throws Exception {
        // Arrange
        String url = "/api/users/me";
        EditUserDto editDto = new EditUserDto(
                "test@kdg.be",
                "testuser",
                "Test",
                "User",
                Visibility.PUBLIC,
                Visibility.PUBLIC,
                false, // inApp
                false  // email
        );

        // Act
        String response = mockMvc.perform(patch(url)
                        .with(jwt().jwt(j -> j.claim("sub", userId.id().toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(editDto)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto userDto = objectMapper.readValue(response, UserDto.class);

        // Assert
        assertThat(userDto.inAppNotificationsEnabled()).isFalse();
        assertThat(userDto.emailNotificationsEnabled()).isFalse();

        // Verify in DB
        User updatedUser = userRepository.findById(userId).orElseThrow();
        assertThat(updatedUser.getProfile().getNotificationPreferences().inApp()).isFalse();
        assertThat(updatedUser.getProfile().getNotificationPreferences().email()).isFalse();
    }
}
