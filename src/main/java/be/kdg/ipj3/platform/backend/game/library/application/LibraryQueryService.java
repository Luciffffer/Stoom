package be.kdg.ipj3.platform.backend.game.library.application;


import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameQuery;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.order.domain.Order;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderRepository;
import be.kdg.ipj3.platform.backend.game.order.domain.OrderStatus;
import be.kdg.ipj3.platform.backend.user.internalapi.FavouriteGameApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LibraryQueryService {

    private final OrderRepository orderRepository;
    private final FavouriteGameApi favouriteGameApi;
    private final GameRepository gameRepository;

    private final PublicFileManager publicFileManager;
    private final GameHealthCheckService healthChecks;

    public LibraryQueryService(FavouriteGameApi favouriteGameApi, OrderRepository orderRepository, GameRepository gameRepository, PublicFileManager publicFileManager, GameHealthCheckService healthChecks) {
        this.favouriteGameApi = favouriteGameApi;
        this.orderRepository = orderRepository;
        this.gameRepository = gameRepository;
        this.publicFileManager = publicFileManager;
        this.healthChecks = healthChecks;
    }

    public List<GameDto> getAllGames(UserId userId) {
        List<Order> orders = orderRepository.findByUserAndOrderStatus(userId, OrderStatus.PAID);
        List<GameId> ownedGameIds = orders.stream()
                .map(Order::getGameId).toList();

        Set<String> favouriteIds = favouriteGameApi.getFavouriteGameIdsForUser(userId).stream()
                    .map(GameId::value)
                    .collect(Collectors.toSet());

        // Map to GameDtos
        List<Game> games = gameRepository.findAllByIds(ownedGameIds);

        return mapToGameDtos(games, favouriteIds);
    }


    public List<GameDto> getUserLibrary(UserId userId, LibraryQuery query) {

        // Get orders and extract gameIds
        List<Order> orders = orderRepository.findByUserAndOrderStatus(userId, OrderStatus.PAID);
        List<GameId> ownedGameIds = orders.stream()
                .map(Order::getGameId).toList();

        // Get favourite IDs if needed
        Set<String> favouriteIds = new HashSet<>();
        if (query.favouriteCategory()) {
            favouriteIds = favouriteGameApi.getFavouriteGameIdsForUser(userId).stream()
                    .map(GameId::value)
                    .collect(Collectors.toSet());
        }

        // Build GameQuery
        GameQuery gameQuery = query.toGameQuery(favouriteIds);

        List<Game> games = gameRepository.findByQueryAndIds(gameQuery, ownedGameIds);

        return mapToGameDtos(games, favouriteIds);
    }


    private List<GameDto> mapToGameDtos(List<Game> games, Set<String> favouriteIds) {
        return games.stream()
                .map(game -> GameDto.fromDomain(
                        game,
                        healthChecks.isGameOnline(game.getGameId()),
                        publicFileManager,
                        favouriteIds.contains(game.getGameId().value())
                ))
                .toList();
    }
}

