package be.kdg.ipj3.platform.backend.game.order.application;

import be.kdg.ipj3.platform.backend.common.application.email.EmailService;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.config.PaymentConfig;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.CheckoutSessionDto;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.OrderDto;
import be.kdg.ipj3.platform.backend.game.order.domain.*;
import be.kdg.ipj3.platform.backend.game.order.domain.exception.UserAlreadyOwnsGameException;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;

import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging.publisher.AnalyticsEventPublisher analyticsEventPublisher;

    @InjectMocks private OrderService sut;

    private UserId userId;
    private GameId gameId;
    private Order exampleOrder;
    private Game exampleGame;
    private UserDto exampleUser;

    @BeforeEach
    void setUp() {
        userId = UserId.create();
        gameId = new GameId("tictactoe");

        exampleOrder = Order.place(userId, gameId, Money.of(50));

        exampleGame = mock(Game.class);
        exampleUser = mock(UserDto.class);
    }

    @Nested
    class GetOrderOfUserTests {

        @Test
        void shouldReturnOrderDtoWhenUserMatches() {
            // Arrange
            GameInformation gameInfo = mock(GameInformation.class);
            GameInformation.ImageAssets imageAssets = mock(GameInformation.ImageAssets.class);

            given(gameInfo.title()).willReturn("Test Game");
            given(gameInfo.imageAssets()).willReturn(imageAssets);
            given(imageAssets.coverImagePath()).willReturn("cover.jpg");

            given(exampleGame.getGameInformation()).willReturn(gameInfo);

            given(orderRepository.findById(exampleOrder.getId()))
                    .willReturn(Optional.of(exampleOrder));

            given(gameRegistryService.getById(gameId))
                    .willReturn(exampleGame);

            given(publicFileManager.getPublicUrl(anyString()))
                    .willReturn("http://example.com/cover.jpg");

            // Act
            OrderDto result = sut.getOrderOfUser(exampleOrder.getId(), userId);

            // Assert
            assertThat(result).isNotNull();
        }


        @Test
        void shouldThrowNotFoundWhenOrderMissing() {
            // Arrange
            OrderId nonExistentOrderId = OrderId.create();
            given(orderRepository.findById(nonExistentOrderId)).willReturn(Optional.empty());

            // Act + Assert
            assertThatThrownBy(() -> sut.getOrderOfUser(nonExistentOrderId, userId))
                    .isInstanceOf(NotFoundException.class);
        }

        @Test
        void shouldThrowForbiddenWhenDifferentUser() {
            // Arrange
            UserId anotherUser = UserId.create();
            given(orderRepository.findById(exampleOrder.getId())).willReturn(Optional.of(exampleOrder));

            // Act + Assert
            assertThatThrownBy(() -> sut.getOrderOfUser(exampleOrder.getId(), anotherUser))
                    .isInstanceOf(ForbiddenException.class);
        }
    }

    @Nested
    class FindByUserIdTests {

        @Test
        void shouldReturnListOfOrderDtos() {
            // Arrange
            GameInformation gameInfo = mock(GameInformation.class);
            GameInformation.ImageAssets imageAssets = mock(GameInformation.ImageAssets.class);

            given(gameInfo.title()).willReturn("Test Game");
            given(gameInfo.imageAssets()).willReturn(imageAssets);
            given(imageAssets.coverImagePath()).willReturn("cover.jpg");

            given(exampleGame.getGameId()).willReturn(gameId);
            given(exampleGame.getGameInformation()).willReturn(gameInfo);

            given(orderRepository.findByUserId(userId))
                    .willReturn(List.of(exampleOrder));

            given(gameRegistryService.getByIds(anySet()))
                    .willReturn(List.of(exampleGame));

            given(publicFileManager.getPublicUrl(anyString()))
                    .willReturn("http://example.com/cover.jpg");

            // Act
            List<OrderDto> result = sut.findByUserId(userId);

            // Assert
            assertThat(result).hasSize(1);
        }


        @Test
        void shouldReturnEmptyListWhenNoneExist() {
            // Arrange
            given(orderRepository.findByUserId(userId)).willReturn(List.of());

            // Act
            List<OrderDto> result = sut.findByUserId(userId);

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
            given(exampleGame.getGameId()).willReturn(gameId);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(exampleUser.email()).willReturn("test@example.com");
            given(exampleUser.firstName()).willReturn("John");
            given(exampleUser.lastName()).willReturn("Doe");
            given(userApi.getUserById(userId.id())).willReturn(exampleUser);

            given(publicFileManager.getPublicUrl(anyString())).willReturn("http://example.com/cover.jpg");

            // Act
            Order result = sut.markAsPaid(exampleOrder);

            // Assert
            assertThat(result).isEqualTo(exampleOrder);
            assertThat(exampleOrder.getOrderStatus()).isEqualTo(OrderStatus.PAID);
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
            given(exampleGame.getGameId()).willReturn(gameId);
            given(gameRegistryService.getById(gameId)).willReturn(exampleGame);

            given(exampleUser.email()).willReturn("test@example.com");
            given(exampleUser.firstName()).willReturn("John");
            given(exampleUser.lastName()).willReturn("Doe");
            given(userApi.getUserById(userId.id())).willReturn(exampleUser);

            given(publicFileManager.getPublicUrl(anyString())).willReturn("http://example.com/cover.jpg");

            given(orderRepository.findById(exampleOrder.getId())).willReturn(Optional.of(exampleOrder));

            // Act
            sut.updateOrderPaymentStatus(exampleOrder.getId(), OrderStatus.PAID);

            // Assert
            assertThat(exampleOrder.getOrderStatus()).isEqualTo(OrderStatus.PAID);
            verify(orderRepository).save(exampleOrder);
            verify(emailService).sendOrderConfirmation(eq("test@example.com"), any());
        }

        @Test
        void shouldMarkAsFailedWhenStatusIsFailed() {
            // Arrange
            given(orderRepository.findById(exampleOrder.getId())).willReturn(Optional.of(exampleOrder));

            // Act
            sut.updateOrderPaymentStatus(exampleOrder.getId(), OrderStatus.FAILED);

            // Assert
            assertThat(exampleOrder.getOrderStatus()).isEqualTo(OrderStatus.FAILED);
            verify(orderRepository).save(exampleOrder);
            verify(emailService, never()).sendOrderConfirmation(anyString(), any());
        }

        @Test
        void shouldMarkAsCancelledWhenStatusIsCanceled() {
            // Arrange
            given(orderRepository.findById(exampleOrder.getId())).willReturn(Optional.of(exampleOrder));

            // Act
            sut.updateOrderPaymentStatus(exampleOrder.getId(), OrderStatus.CANCELED);

            // Assert
            assertThat(exampleOrder.getOrderStatus()).isEqualTo(OrderStatus.CANCELED);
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
            given(orderRepository.findById(exampleOrder.getId())).willReturn(Optional.of(exampleOrder));

            // Act + Assert
            assertThatThrownBy(() -> sut.updateOrderPaymentStatus(exampleOrder.getId(), OrderStatus.PENDING))
                    .isInstanceOf(IllegalArgumentException.class);

            verify(orderRepository, never()).save(any());
        }
    }
}