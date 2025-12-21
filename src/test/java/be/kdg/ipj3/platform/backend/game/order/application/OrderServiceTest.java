package be.kdg.ipj3.platform.backend.game.order.application;

import be.kdg.ipj3.platform.backend.common.application.email.EmailService;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.config.PaymentConfig;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.CheckoutSessionDto;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.game.order.domain.*;
import be.kdg.ipj3.platform.backend.game.order.domain.exception.UserAlreadyOwnsGameException;
import be.kdg.ipj3.platform.backend.user.internalapi.UserApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserView;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private GameRegistryService gameRegistryService;
    @Mock private UserApi userApi;
    @Mock private EmailService emailService;
    @Mock private PublicFileManager publicFileManager;
    @Mock private PaymentProvider paymentProvider;
    @Mock private PaymentConfig paymentConfig;

    @InjectMocks private OrderService sut;

    private UserId userId;
    private GameId gameId;
    private OrderId orderId;

    private Order exampleOrder;
    private Game exampleGame;
    private UserView exampleUser;

    @BeforeEach
    void setup() {
        userId = UserId.create();
        gameId = new GameId("tictactoe");
        orderId = OrderId.create();

        exampleGame = mock(Game.class);
        exampleOrder = mock(Order.class);
        exampleUser = mock(UserView.class);
    }


    // region GetOrderOfUser

    @Test
    void getOrderOfUserShouldReturnOrderWhenUserMatches() {
        // Arrange
        when(exampleOrder.getUserId()).thenReturn(userId);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(exampleOrder));

        // Act
        Order result = sut.getOrderOfUser(orderId, userId);

        // Assert
        assertThat(result).isEqualTo(exampleOrder);
    }

    @Test
    void getOrderOfUserShouldThrowNotFoundWhenOrderMissing() {
        // Arrange
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.getOrderOfUser(orderId, userId));
    }

    @Test
    void getOrderOfUserShouldThrowForbiddenWhenDifferentUser() {
        // Arrange
        UserId anotherUser = new UserId(UUID.randomUUID());
        when(exampleOrder.getUserId()).thenReturn(anotherUser);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(exampleOrder));

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> sut.getOrderOfUser(orderId, userId));
    }

    // endregion

    // region findByUserId

    @Test
    void findByUserIdShouldReturnListOfOrders() {
        // Arrange
        when(orderRepository.findByUserId(userId)).thenReturn(List.of(exampleOrder));

        // Act
        List<Order> result = sut.findByUserId(userId);

        // Assert
        assertThat(result).containsExactly(exampleOrder);
    }

    @Test
    void findByUserIdShouldReturnEmptyListWhenNoneExist() {
        // Arrange
        when(orderRepository.findByUserId(userId)).thenReturn(List.of());

        // Act
        List<Order> result = sut.findByUserId(userId);

        // Assert
        assertThat(result).isEmpty();
    }

    // endregion

    // region doesUserOwnGame

    @Test
    void doesUserOwnGameShouldReturnTrueWhenPaidOrderExists() {
        // Arrange
        when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of(exampleOrder));

        // Act
        boolean result = sut.doesUserOwnGame(userId, gameId);

        // Assert
        assertTrue(result);
    }

    @Test
    void doesUserOwnGameShouldReturnFalseWhenNoPaidOrderExists() {
        // Arrange
        when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of());

        // Act
        boolean result = sut.doesUserOwnGame(userId, gameId);

        // Assert
        assertFalse(result);
    }

    // endregion

    // region create

    @Test
    void createShouldSaveAndReturnOrder() {
        // Arrange
        Money expectedPrice = Money.of(50);
        String checkoutUrl = "https://checkout.example.com/session123";
        CheckoutSessionDto sessionDto = new CheckoutSessionDto(checkoutUrl);

        // Mock game and its information
        GameInformation gameInfo = mock(GameInformation.class);
        when(gameInfo.price()).thenReturn(expectedPrice);
        when(gameInfo.title()).thenReturn("Test Game");
        when(exampleGame.getGameInformation()).thenReturn(gameInfo);
        when(gameRegistryService.getById(gameId)).thenReturn(exampleGame);

        when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of());

        // Mock payment provider
        when(paymentProvider.createCheckoutSession(any(Order.class), eq("Test Game")))
                .thenReturn(sessionDto);

        // Act
        Order result = sut.create(userId, gameId);

        // Assert
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();

        assertThat(result).isNotNull();
        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getGameId()).isEqualTo(gameId);
        assertThat(saved.getPriceAtPurchase()).isEqualTo(expectedPrice);

        // Verify payment provider was called
        verify(paymentProvider).createCheckoutSession(any(Order.class), eq("Test Game"));
    }

    @Test
    void createShouldThrowWhenUserAlreadyOwnsGame() {
        // Arrange
        Money expectedPrice = Money.of(50);

        // Mock game - only what's needed before the exception
        GameInformation gameInfo = mock(GameInformation.class);
        when(gameInfo.price()).thenReturn(expectedPrice);
        when(exampleGame.getGameInformation()).thenReturn(gameInfo);
        when(gameRegistryService.getById(gameId)).thenReturn(exampleGame);

        when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of(exampleOrder));

        // Act & Assert
        assertThrows(UserAlreadyOwnsGameException.class, () -> sut.create(userId, gameId));

        // Verify save was never called since exception was thrown
        verify(orderRepository, never()).save(any());
        verify(paymentProvider, never()).createCheckoutSession(any(), any());
    }

    @Test
    void createShouldUsePriceFromGame() {
        // Arrange
        Money expectedPrice = Money.of(50);
        String checkoutUrl = "https://checkout.example.com/session123";
        CheckoutSessionDto sessionDto = new CheckoutSessionDto(checkoutUrl);

        // Mock game and its information
        GameInformation gameInfo = mock(GameInformation.class);
        GameInformation.ImageAssets imageAssets = mock(GameInformation.ImageAssets.class);
        lenient().when(gameInfo.price()).thenReturn(expectedPrice);
        lenient().when(gameInfo.title()).thenReturn("Test Game");
        lenient().when(gameInfo.imageAssets()).thenReturn(imageAssets);
        lenient().when(imageAssets.coverImagePath()).thenReturn("cover.jpg");
        lenient().when(exampleGame.getGameInformation()).thenReturn(gameInfo);
        lenient().when(gameRegistryService.getById(gameId)).thenReturn(exampleGame);

        // Mock user for email
        lenient().when(exampleUser.email()).thenReturn("test@example.com");
        lenient().when(exampleUser.firstName()).thenReturn("John");
        lenient().when(exampleUser.lastName()).thenReturn("Doe");
        lenient().when(userApi.getUserById(any(UUID.class))).thenReturn(exampleUser);

        // Mock orders repository
        lenient().when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of());

        // Mock payment provider
        lenient().when(paymentProvider.createCheckoutSession(any(Order.class), eq("Test Game")))
                .thenReturn(sessionDto);

        // Act
        sut.create(userId, gameId);

        // Assert
        verify(orderRepository, atLeastOnce()).save(argThat(order ->
                order.getUserId().equals(userId)
                        && order.getGameId().equals(gameId)
                        && order.getPriceAtPurchase().equals(expectedPrice)
        ));
    }




    @Test
    void createShouldNotSaveOrderWhenPaymentProviderFails() {
        // Arrange
        Money expectedPrice = Money.of(50);

        // Mock game and its information
        GameInformation gameInfo = mock(GameInformation.class);
        when(gameInfo.price()).thenReturn(expectedPrice);
        when(gameInfo.title()).thenReturn("Test Game");
        when(exampleGame.getGameInformation()).thenReturn(gameInfo);
        when(gameRegistryService.getById(gameId)).thenReturn(exampleGame);

        when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of());

        // Mock payment provider to throw exception
        when(paymentProvider.createCheckoutSession(any(Order.class), eq("Test Game")))
                .thenThrow(new RuntimeException("Payment provider error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> sut.create(userId, gameId));

        // Verify save was never called since payment provider failed
        verify(orderRepository, never()).save(any());
    }

    // endregion

    // region markAsPaid

    @Test
    void markAsPaidShouldSendConfirmationEmail() {
        // Arrange
        Money price = Money.of(50);

        // Mock game and its information
        GameInformation gameInfo = mock(GameInformation.class);
        GameInformation.ImageAssets imageAssets = mock(GameInformation.ImageAssets.class);
        when(gameInfo.price()).thenReturn(price);
        when(gameInfo.title()).thenReturn("Test Game");
        when(gameInfo.description()).thenReturn("Test Description");
        when(gameInfo.imageAssets()).thenReturn(imageAssets);
        when(imageAssets.coverImagePath()).thenReturn("cover.jpg");
        when(exampleGame.getGameInformation()).thenReturn(gameInfo);
        when(gameRegistryService.getById(gameId)).thenReturn(exampleGame);

        // Mock user for email
        when(exampleUser.email()).thenReturn("test@example.com");
        when(exampleUser.firstName()).thenReturn("John");
        when(exampleUser.lastName()).thenReturn("Doe");
        when(userApi.getUserById(userId.id())).thenReturn(exampleUser);

        // Mock file manager
        when(publicFileManager.getPublicUrl(anyString())).thenReturn("http://example.com/cover.jpg");

        when(exampleOrder.getId()).thenReturn(orderId);
        when(exampleOrder.getUserId()).thenReturn(userId);
        when(exampleOrder.getGameId()).thenReturn(gameId);
        when(exampleOrder.getPriceAtPurchase()).thenReturn(price);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(exampleOrder));

        // Act
        Order result = sut.markAsPaid(orderId);

        // Assert
        assertThat(result).isEqualTo(exampleOrder);
        verify(emailService).sendOrderConfirmation(eq("test@example.com"), any());
        verify(userApi).getUserById(userId.id());
        verify(gameRegistryService).getById(gameId);
    }

    @Test
    void markAsPaidShouldThrowNotFoundWhenOrderDoesNotExist() {
        // Arrange
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> sut.markAsPaid(orderId));
        verify(emailService, never()).sendOrderConfirmation(anyString(), any());
    }

    // endregion
}