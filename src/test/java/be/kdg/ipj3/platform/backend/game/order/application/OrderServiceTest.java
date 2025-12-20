package be.kdg.ipj3.platform.backend.game.order.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.order.domain.*;
import be.kdg.ipj3.platform.backend.game.order.domain.exception.UserAlreadyOwnsGameException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private GameRegistryService gameRegistryService;

    @InjectMocks private OrderService sut;

    private UserId userId;
    private GameId gameId;
    private OrderId orderId;

    private Order exampleOrder;
    private Game exampleGame;

    @BeforeEach
    void setup() {
        userId = UserId.create();
        gameId = new GameId("tictactoe");
        orderId = OrderId.create();

        exampleGame = mock(Game.class);
        exampleOrder = mock(Order.class);
        // NOTE: All previous stubbings have been removed from here and moved
        // to the specific test methods where they are actually used.
        // This resolves the UnnecessaryStubbingException.
    }


    // region GetOrderOfUser

    @Test
    void getOrderOfUserShouldReturnOrderWhenUserMatches() {
        // Arrange
        when(exampleOrder.getUserId()).thenReturn(userId); // <--- Necessary stubbing added here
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
        when(exampleOrder.getUserId()).thenReturn(anotherUser); // <--- Necessary stubbing added here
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

    private void arrangeGameStub(Money price) {
        GameInformation gameInfo = mock(GameInformation.class);
        when(gameInfo.price()).thenReturn(price); // <--- Necessary stubbing added here
        when(exampleGame.getGameInformation()).thenReturn(gameInfo); // <--- Necessary stubbing added here
        when(gameRegistryService.getById(gameId)).thenReturn(exampleGame);
    }

    @Test
    void createShouldSaveAndReturnOrder() {
        // Arrange
        Money expectedPrice = Money.of(50);
        arrangeGameStub(expectedPrice);

        when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of());

        // Allow save() to do nothing
        doNothing().when(orderRepository).save(any(Order.class));

        // Act
        Order result = sut.create(userId, gameId);

        // Assert: capture what was passed to save(...)
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();

        assertThat(result).isEqualTo(saved); // result should be the created order
        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getGameId()).isEqualTo(gameId);
        assertThat(saved.getPriceAtPurchase()).isEqualTo(expectedPrice);
    }


    @Test
    void createShouldThrowWhenUserAlreadyOwnsGame() {
        // Arrange
        arrangeGameStub(Money.of(50));

        when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of(exampleOrder));

        // Act & Assert
        assertThrows(UserAlreadyOwnsGameException.class, () -> sut.create(userId, gameId));
    }

    @Test
    void createShouldUsePriceFromGame() {
        // Arrange
        Money expectedPrice = Money.of(50);
        arrangeGameStub(expectedPrice);

        when(orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID))
                .thenReturn(List.of());

        sut.create(userId, gameId);

        // Assert: We verify save was called with an order created via `Order.place(...)`
        verify(orderRepository).save(argThat(order ->
                order.getUserId().equals(userId)
                        && order.getGameId().equals(gameId)
                        && order.getPriceAtPurchase().equals(expectedPrice)
        ));
    }

    // endregion
}