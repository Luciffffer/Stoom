package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.internalapi.events.AddTokensToUserEvent;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserEventListenerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserEventListener sut;

    private UserId userId;
    private User user;

    @BeforeEach
    void setup() {
        userId = UserId.create();
        user = mock(User.class);
    }

    @Test
    void handleAddTokensToUserEventShouldAddTokensWhenUserExists() {
        // Arrange
        int tokenAmount = 100;
        AddTokensToUserEvent event = new AddTokensToUserEvent(userId, tokenAmount);
        given(user.getUsername()).willReturn(new Username("testuser"));
        given(userRepository.findById(userId)).willReturn(Optional.of(user));

        // Act
        sut.handleAddTokensToUserEvent(event);

        // Assert
        verify(user).addTokens(tokenAmount);
        verify(userRepository).save(user);
    }

    @Test
    void handleAddTokensToUserEventShouldThrowWhenUserNotFound() {
        // Arrange
        int tokenAmount = 50;
        AddTokensToUserEvent event = new AddTokensToUserEvent(userId, tokenAmount);
        given(userRepository.findById(userId)).willReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> sut.handleAddTokensToUserEvent(event))
                .isInstanceOf(RuntimeException.class);

        verify(user, never()).addTokens(anyInt());
        verify(userRepository, never()).save(any());
    }

    @Test
    void handleAddTokensToUserEventShouldThrowWhenTokenAmountIsZero() {
        // Arrange
        int tokenAmount = 0;
        AddTokensToUserEvent event = new AddTokensToUserEvent(userId, tokenAmount);

        // Act & Assert
        assertThatThrownBy(() -> sut.handleAddTokensToUserEvent(event))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token amount must be positive");

        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void handleAddTokensToUserEventShouldThrowWhenTokenAmountIsNegative() {
        // Arrange
        int tokenAmount = -10;
        AddTokensToUserEvent event = new AddTokensToUserEvent(userId, tokenAmount);

        // Act & Assert
        assertThatThrownBy(() -> sut.handleAddTokensToUserEvent(event))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token amount must be positive");

        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void handleAddTokensToUserEventShouldCallAddTokensWithCorrectAmount() {
        // Arrange
        int tokenAmount = 250;
        AddTokensToUserEvent event = new AddTokensToUserEvent(userId, tokenAmount);
        given(user.getUsername()).willReturn(new Username("testuser"));
        given(userRepository.findById(userId)).willReturn(Optional.of(user));

        ArgumentCaptor<Integer> tokenCaptor = ArgumentCaptor.forClass(Integer.class);

        // Act
        sut.handleAddTokensToUserEvent(event);

        // Assert
        verify(user).addTokens(tokenCaptor.capture());
        assertThat(tokenCaptor.getValue()).isEqualTo(tokenAmount);
    }

    @Test
    void handleAddTokensToUserEventShouldSaveUserAfterAddingTokens() {
        // Arrange
        int tokenAmount = 75;
        AddTokensToUserEvent event = new AddTokensToUserEvent(userId, tokenAmount);
        given(user.getUsername()).willReturn(new Username("testuser"));
        given(userRepository.findById(userId)).willReturn(Optional.of(user));

        // Act
        sut.handleAddTokensToUserEvent(event);

        // Assert
        verify(userRepository).save(user);
    }

    @Test
    void handleAddTokensToUserEventShouldHandlePositiveTokenAmounts() {
        // Arrange
        int tokenAmount = 1;
        AddTokensToUserEvent event = new AddTokensToUserEvent(userId, tokenAmount);
        given(user.getUsername()).willReturn(new Username("testuser"));
        given(userRepository.findById(userId)).willReturn(Optional.of(user));

        // Act
        sut.handleAddTokensToUserEvent(event);

        // Assert
        verify(user).addTokens(1);
        verify(userRepository).save(user);
    }
}