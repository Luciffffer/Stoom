package be.kdg.ipj3.platform.backend.game.order.application;

import be.kdg.ipj3.platform.backend.common.application.email.EmailService;
import be.kdg.ipj3.platform.backend.common.application.email.templatedata.OrderConfirmationTemplateData;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.config.PaymentConfig;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.CheckoutSessionDto;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.OrderDto;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderId;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderRepository;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;
import be.kdg.ipj3.platform.backend.game.order.domain.exception.UserAlreadyOwnsGameException;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.game.api.events.GameAddedToLibraryEvent;
import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging.publisher.AnalyticsEventPublisher;
import jakarta.transaction.Transactional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Transactional
@Service
public class OrderService {


    private static final Logger log = LogManager.getLogger(OrderService.class);
    private final OrderRepository orderRepository;
    private final GameRegistryService gameRegistryService;
    private final UserApi userApi;
    private final EmailService emailService;
    private final PublicFileManager publicFileManager;
    private final PaymentProvider paymentProvider;
    private final PaymentConfig paymentConfig;
    private final ApplicationEventPublisher eventPublisher;
    private final AnalyticsEventPublisher analyticsEventPublisher;

    public OrderService(
            EmailService emailService,
            GameRegistryService gameRegistryService,
            OrderRepository orderRepository,
            UserApi userApi,
            PublicFileManager publicFileManager,
            PaymentProvider paymentProvider,
            PaymentConfig paymentConfig,
            ApplicationEventPublisher eventPublisher,
            AnalyticsEventPublisher analyticsEventPublisher
    ) {
        this.emailService = emailService;
        this.gameRegistryService = gameRegistryService;
        this.orderRepository = orderRepository;
        this.userApi = userApi;
        this.publicFileManager = publicFileManager;
        this.paymentProvider = paymentProvider;
        this.paymentConfig = paymentConfig;
        this.eventPublisher = eventPublisher;
        this.analyticsEventPublisher = analyticsEventPublisher;
    }

    public OrderDto getOrderOfUser(OrderId orderId, UserId authenticatedUserId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order with id " + orderId + " not found"));

        if (!order.getUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("You can only view your own orders");
        }

        Game game = gameRegistryService.getById(order.getGameId());

        return OrderDto.from(order, game, publicFileManager);

    }

    public List<OrderDto> findByUserId(UserId userId) {
        List<Order> orders = orderRepository.findByUserId(userId);

        if (orders.isEmpty()) {
            return List.of();
        }

        Set<GameId> gameIds = orders.stream()
                .map(Order::getGameId)
                .collect(Collectors.toSet());

        List<Game> games = gameRegistryService.getByIds(gameIds);

        Map<GameId, Game> gamesById = games.stream()
                .collect(Collectors.toMap(Game::getGameId, game -> game));

        return orders.stream()
                .map(order -> OrderDto.from(order, gamesById.get(order.getGameId()), publicFileManager))
                .toList();
    }

    public boolean doesUserOwnGame(UserId userId, GameId gameId) {
        return !orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID).isEmpty();
    }

    public Order create(final UserId userId, final GameId gameId) {
        // retrieve game
        final Game game = gameRegistryService.getById(gameId);
        final Money priceAtPurchase = game.getGameInformation().price();

        // check if user already purchased the game
        if (!orderRepository.findByUserIdAndGameIdAndOrderStatus(userId, gameId, OrderStatus.PAID).isEmpty()) {
            throw new UserAlreadyOwnsGameException(userId, gameId);
        }

        // create order
        final Order order = Order.place(userId, gameId, priceAtPurchase);

        // If payment is disabled, mark as paid immediately
        if ("disabled".equalsIgnoreCase(paymentConfig.getProvider())) {
            order.markAsPaid(order.getPriceAtPurchase());
        }

        CheckoutSessionDto session = paymentProvider.createCheckoutSession(order, game.getGameInformation().title());
        order.updateCheckoutSession(session.checkoutUrl());

        // Persists if session creation was successful
        orderRepository.save(order);

        // return orderDto
        return order;
    }


    public Order markAsPaid(final Order order) {
        final UserDto user = userApi.getUserById(order.getUserId().id());

        order.markAsPaid(order.getPriceAtPurchase());

        // send confirmation email
        final Game game = gameRegistryService.getById(order.getGameId());
        sendConfirmationEmail(order, user, game);

        // publish notification event
        eventPublisher.publishEvent(new GameAddedToLibraryEvent(
                order.getUserId().id(),
                game.getGameId().value(),
                game.getGameInformation().title(),
                order.getId().id()
        ));

        // publish analytics event
        analyticsEventPublisher.publishPaymentMade(
                order.getUserId(),
                order.getGameId(),
                order.getPriceAtPurchase().amount().doubleValue()
        );

        return order;
    }


    private void sendConfirmationEmail(Order order, UserDto user, Game game) {

        OrderConfirmationTemplateData templateData =
                new OrderConfirmationTemplateData(
                        user.email(),
                        user.firstName(),
                        user.lastName(),
                        game.getGameInformation().title(),
                        game.getGameInformation().description(),
                        game.getGameInformation().price().amount().toString(),
                        publicFileManager.getPublicUrl(game.getGameInformation().imageAssets().coverImagePath()),
                        order.getId().id().toString(),
                        order.getPriceAtPurchase().amount().toString(),
                        "0",
                        order.getPriceAtPurchase().amount().toString()
                );

        emailService.sendOrderConfirmation(user.email(), templateData);
    }

    public void updateOrderPaymentStatus(OrderId orderId, OrderStatus newOrderStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(orderId::notFound);

        switch (newOrderStatus) {
            case PAID -> markAsPaid(order);
            case FAILED -> order.markAsFailed();
            case CANCELED -> order.markAsCancelled();
            default -> throw new IllegalArgumentException("Unknown status: " + newOrderStatus);
        }

        log.info("Updated order payment status, orderId: {}, paymentStatus: {}",
                orderId, order.getOrderStatus());

        orderRepository.save(order);
    }


}
