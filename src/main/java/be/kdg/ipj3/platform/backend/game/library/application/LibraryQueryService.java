package be.kdg.ipj3.platform.backend.game.library.application;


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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LibraryQueryService {

    private final OrderRepository orderRepository;
    private final FavouriteGameApi favouriteGameApi;
    private final GameRepository gameRepository;

    public LibraryQueryService(FavouriteGameApi favouriteGameApi, OrderRepository orderRepository, GameRepository gameRepository) {
        this.favouriteGameApi = favouriteGameApi;
        this.orderRepository = orderRepository;
        this.gameRepository = gameRepository;
    }

    public List<Game> getAllGames(UserId userId) {
//        orderRepositoryposi.findbyuser

        return List.of();
    }


    public List<Game> getUserLibrary(UserId userId, LibraryQuery query) {
        // Get orders and extract gameIds
        List<Order> orders = orderRepository.findByUserAndOrderStatus(userId, OrderStatus.PAID);
        Set<GameId> ownedGameIds = orders.stream()
                .map(Order::getGameId)
                .collect(Collectors.toSet());

        // Get favourite IDs if needed
        Set<String> favouriteIds = new HashSet<>();
        if (query.favouriteCategory()) {
            favouriteIds = favouriteGameApi.getFavouriteGameIdsForUser(userId).stream()
                    .map(GameId::value)
                    .collect(Collectors.toSet());
        }

        // Convert LibraryQuery.SortOrder to GameQuery.SortOrder
        GameQuery.SortOrder gameSortOrder = mapToGameSortOrder(query.sortOrder());

        // Build GameQuery
        GameQuery gameQuery = new GameQuery(
                query.searchTerm(),
                query.categories(),
                gameSortOrder,
                query.favouriteCategory(),
                favouriteIds
        );

        return gameRepository.findByQueryAndIds(gameQuery, new ArrayList<>(ownedGameIds));
    }

    private GameQuery.SortOrder mapToGameSortOrder(LibraryQuery.SortOrder librarySortOrder) {
        return switch(librarySortOrder) {
            case TITLE_ASC -> GameQuery.SortOrder.TITLE_ASC;
            case TITLE_DESC -> GameQuery.SortOrder.TITLE_DESC;
            case OLDEST -> GameQuery.SortOrder.OLDEST;
            case NEWEST -> GameQuery.SortOrder.NEWEST;
        };
    }
}

