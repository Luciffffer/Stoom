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
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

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
    void setUp() {
        userId = UserId.create();
        gameId = new GameId("tictactoe");
        orderId = OrderId.create();

        exampleGame = mock(Game.class);
        exampleOrder = mock(Order.class);
        exampleUser = mock(UserView.class);
    }

    @Nested
    class GetOrderOfUserTests {

        @Test
        void shouldReturnOrderWhenUserMatches() {
            // Arrange
            given(exampleOrder.getUserId()).willReturn(userId);
            given(orderRepository.findById(orderId)).willReturn(Optional.of(exampleOrder));

            // Act
            Order result = sut.getOrderOfUser(orderId, userId);

            // Assert
            assertThat(result).isEqualTo(exampleOrder);
        }

        @Test
        void shouldThrowNotFoundWhenOrderMissing() {
            // Arrange
            given(orderRepository.findById(orderId)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> sut.getOrderOfUser(orderId, userId))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        void shouldThrowForbiddenWhenDifferentUser() {
            // Arrange
            UserId anotherUser = new UserId(UUID.randomUUID());
            given(exampleOrder.getUserId()).willReturn(anotherUser);
            given(orderRepository.findById(orderId)).willReturn(Optional.of(exampleOrder));

            // Act + Assert
            assertThatThrownBy(() -> sut.getOrderOfUser(orderId, userId))
                    .isInstanceOf(ForbiddenException.class);
        }
    }

    @Nested
    class FindByUserIdTests {

        @Test
        void shouldReturnListOfOrders() {
            // Arrange
            given(orderRepository.findByUserId(userId)).willReturn(List.of(exampleOrder));

            // Act
            List<Order> result = sut.findByUserId(userId);

            // Assert
            assertThat(result).hasSize(1).contains(exampleOrder);
        }

        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            // Arrange
            given(orderRepository.findByUserId(userId)).willReturn(List.of());

            // Act
            List<Order> result = sut.findByUserId(userId);

            // Assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class DoesUserOwnGameTests {

        @Test
        void shouldReturnTrueWhenPaidOrderExists() {
            // Arrange
            given(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                    .willReturn(List.of(exampleOrder));

            // Act
            boolean result = sut.doesUserOwnGame(userId, gameId);

            // Assert
            assertThat(result).isTrue();
        }

        @Test
        void shouldReturnFalseWhenNoPaidOrderExists() {
            // Arrange
            given(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                    .willReturn(List.of());

            // Act
            boolean result = sut.doesUserOwnGame(userId, gameId);

            // Assert
            assertThat(result).isFalse();
        }
    }

    @Nested
    class CreateTests {

        @Test
        void shouldSaveAndReturnOrder() {
            // Arrange
            Money expectedPrice = Money.of(50);
            String checkoutUrl = "https://checkout.example.com/session123";
            CheckoutSessionDto sessionDto = new CheckoutSessionDto(checkoutUrl);

            GameInformation gameInfo = mock(GameInformation.class);
            given(gameInfo.price()).willReturn(expectedPrice);
            given(gameInfo.title()).willReturn("Test Game");
            given(exampleGame.getGameInformation()).willReturn(gameInfo);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                    .willReturn(List.of());

            given(paymentConfig.getProvider()).willReturn("stripe");
            given(paymentProvider.createCheckoutSession(any(Order.class), eq("Test Game")))
                    .willReturn(sessionDto);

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

            verify(paymentProvider).createCheckoutSession(any(Order.class), eq("Test Game"));
        }

        @Test
        void shouldThrowWhenUserAlreadyOwnsGame() {
            // Arrange
            Money expectedPrice = Money.of(50);

            GameInformation gameInfo = mock(GameInformation.class);
            given(gameInfo.price()).willReturn(expectedPrice);
            given(exampleGame.getGameInformation()).willReturn(gameInfo);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                    .willReturn(List.of(exampleOrder));

            // Act + Assert
            assertThatThrownBy(() -> sut.create(userId, gameId))
                    .isInstanceOf(UserAlreadyOwnsGameException.class);

            verify(orderRepository, never()).save(any());
            verify(paymentProvider, never()).createCheckoutSession(any(), any());
        }

        @Test
        void shouldUsePriceFromGame() {
            // Arrange
            Money expectedPrice = Money.of(50);
            String checkoutUrl = "https://checkout.example.com/session123";
            CheckoutSessionDto sessionDto = new CheckoutSessionDto(checkoutUrl);

            GameInformation gameInfo = mock(GameInformation.class);
            given(gameInfo.price()).willReturn(expectedPrice);
            given(gameInfo.title()).willReturn("Test Game");
            given(exampleGame.getGameInformation()).willReturn(gameInfo);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                    .willReturn(List.of());

            given(paymentConfig.getProvider()).willReturn("stripe");
            given(paymentProvider.createCheckoutSession(any(Order.class), eq("Test Game")))
                    .willReturn(sessionDto);

            // Act
            sut.create(userId, gameId);

            // Assert
            verify(orderRepository).save(argThat(order ->
                    order.getUserId().equals(userId)
                            && order.getGameId().equals(gameId)
                            && order.getPriceAtPurchase().equals(expectedPrice)
            ));
        }

        @Test
        void shouldNotSaveOrderWhenPaymentProviderFails() {
            // Arrange
            Money expectedPrice = Money.of(50);

            GameInformation gameInfo = mock(GameInformation.class);
            given(gameInfo.price()).willReturn(expectedPrice);
            given(gameInfo.title()).willReturn("Test Game");
            given(exampleGame.getGameInformation()).willReturn(gameInfo);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                    .willReturn(List.of());

            given(paymentConfig.getProvider()).willReturn("stripe");
            given(paymentProvider.createCheckoutSession(any(Order.class), eq("Test Game")))
                    .willThrow(new RuntimeException("Payment provider error"));

            // Act + Assert
            assertThatThrownBy(() -> sut.create(userId, gameId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Payment provider error");

            verify(orderRepository, never()).save(any());
        }

        @Test
        void shouldMarkAsPaidWhenPaymentIsDisabled() {
            // Arrange
            Money expectedPrice = Money.of(50);
            String checkoutUrl = "https://checkout.example.com/session123";
            CheckoutSessionDto sessionDto = new CheckoutSessionDto(checkoutUrl);

            GameInformation gameInfo = mock(GameInformation.class);
            given(gameInfo.price()).willReturn(expectedPrice);
            given(gameInfo.title()).willReturn("Test Game");
            given(exampleGame.getGameInformation()).willReturn(gameInfo);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                    .willReturn(List.of());

            given(paymentConfig.getProvider()).willReturn("disabled");
            given(paymentProvider.createCheckoutSession(any(Order.class), eq("Test Game")))
                    .willReturn(sessionDto);

            // Act
            Order result = sut.create(userId, gameId);

            // Assert
            verify(orderRepository).save(any(Order.class));
            verify(paymentProvider).createCheckoutSession(any(Order.class), eq("Test Game"));
            assertThat(result).isNotNull();
        }
    }

    @Nested
    class MarkAsPaidTests {

        @Test
        void shouldSendConfirmationEmailAndMarkOrderAsPaid() {
            // Arrange
            Money price = Money.of(50);

            GameInformation gameInfo = mock(GameInformation.class);
            GameInformation.ImageAssets imageAssets = mock(GameInformation.ImageAssets.class);
            given(gameInfo.price()).willReturn(price);
            given(gameInfo.title()).willReturn("Test Game");
            given(gameInfo.description()).willReturn("Test Description");
            given(gameInfo.imageAssets()).willReturn(imageAssets);
            given(imageAssets.coverImagePath()).willReturn("cover.jpg");
            given(exampleGame.getGameInformation()).willReturn(gameInfo);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(exampleUser.email()).willReturn("test@example.com");
            given(exampleUser.firstName()).willReturn("John");
            given(exampleUser.lastName()).willReturn("Doe");
            given(userApi.getUserById(userId.id())).willReturn(exampleUser);

            given(publicFileManager.getPublicUrl(anyString())).willReturn("http://example.com/cover.jpg");

            given(exampleOrder.getId()).willReturn(orderId);
            given(exampleOrder.getUserId()).willReturn(userId);
            given(exampleOrder.getGameId()).willReturn(gameId);
            given(exampleOrder.getPriceAtPurchase()).willReturn(price);

            // Act
            Order result = sut.markAsPaid(exampleOrder);

            // Assert
            assertThat(result).isEqualTo(exampleOrder);
            verify(exampleOrder).markAsPaid(price);
            verify(emailService).sendOrderConfirmation(eq("test@example.com"), any());
            verify(userApi).getUserById(userId.id());
            verify(gameRegistryService).getById(gameId);
        }
    }

    @Nested
    class UpdateOrderPaymentStatusTests {

        @Test
        void shouldMarkAsPaidWhenStatusIsPaid() {
            // Arrange
            Money price = Money.of(50);

            GameInformation gameInfo = mock(GameInformation.class);
            GameInformation.ImageAssets imageAssets = mock(GameInformation.ImageAssets.class);
            given(gameInfo.price()).willReturn(price);
            given(gameInfo.title()).willReturn("Test Game");
            given(gameInfo.description()).willReturn("Test Description");
            given(gameInfo.imageAssets()).willReturn(imageAssets);
            given(imageAssets.coverImagePath()).willReturn("cover.jpg");
            given(exampleGame.getGameInformation()).willReturn(gameInfo);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(exampleUser.email()).willReturn("test@example.com");
            given(exampleUser.firstName()).willReturn("John");
            given(exampleUser.lastName()).willReturn("Doe");
            given(userApi.getUserById(userId.id())).willReturn(exampleUser);

            given(publicFileManager.getPublicUrl(anyString())).willReturn("http://example.com/cover.jpg");

            given(exampleOrder.getId()).willReturn(orderId);
            given(exampleOrder.getUserId()).willReturn(userId);
            given(exampleOrder.getGameId()).willReturn(gameId);
            given(exampleOrder.getPriceAtPurchase()).willReturn(price);
            given(exampleOrder.getOrderStatus()).willReturn(OrderStatus.PAID);
            given(orderRepository.findById(orderId)).willReturn(Optional.of(exampleOrder));

            // Act
            sut.updateOrderPaymentStatus(orderId, OrderStatus.PAID);

            // Assert
            verify(exampleOrder).markAsPaid(price);
            verify(orderRepository).save(exampleOrder);
            verify(emailService).sendOrderConfirmation(eq("test@example.com"), any());
        }

        @Test
        void shouldMarkAsFailedWhenStatusIsFailed() {
            // Arrange
            given(exampleOrder.getOrderStatus()).willReturn(OrderStatus.FAILED);
            given(orderRepository.findById(orderId)).willReturn(Optional.of(exampleOrder));

            // Act
            sut.updateOrderPaymentStatus(orderId, OrderStatus.FAILED);

            // Assert
            verify(exampleOrder).markAsFailed();
            verify(orderRepository).save(exampleOrder);
            verify(emailService, never()).sendOrderConfirmation(anyString(), any());
        }

        @Test
        void shouldMarkAsCancelledWhenStatusIsCanceled() {
            // Arrange
            given(exampleOrder.getOrderStatus()).willReturn(OrderStatus.CANCELED);
            given(orderRepository.findById(orderId)).willReturn(Optional.of(exampleOrder));

            // Act
            sut.updateOrderPaymentStatus(orderId, OrderStatus.CANCELED);

            // Assert
            verify(exampleOrder).markAsCancelled();
            verify(orderRepository).save(exampleOrder);
            verify(emailService, never()).sendOrderConfirmation(anyString(), any());
        }

        @Test
        void shouldThrowNotFoundWhenOrderDoesNotExist() {
            // Arrange
            OrderId nonExistentOrderId = OrderId.create();
            given(orderRepository.findById(nonExistentOrderId)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> sut.updateOrderPaymentStatus(nonExistentOrderId, OrderStatus.PAID))
                    .isInstanceOf(NotFoundException.class);

            verify(orderRepository, never()).save(any());
            verify(emailService, never()).sendOrderConfirmation(anyString(), any());
        }

        @Test
        void shouldThrowForUnknownStatus() {
            // Arrange
            given(orderRepository.findById(orderId)).willReturn(Optional.of(exampleOrder));

            // Act + Assert
            assertThatThrownBy(() -> sut.updateOrderPaymentStatus(orderId, OrderStatus.PENDING))
                    .isInstanceOf(IllegalArgumentException.class);

            verify(orderRepository, never()).save(any());
        }
    }
}