package be.kdg.ipj3.platform.backend.game.library.application;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameQuery;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


public record LibraryQuery(
        Optional<String> searchTerm,
        Set<Category> categories,
        SortOrder sortOrder,
        boolean favouriteCategory
) {
    public static LibraryQuery fromRequest(
            String query,
            List<String> categories,
            String sort,
            boolean favouriteCategory
    ) {
        Optional<String> searchTerm = Optional.ofNullable(query)
                .filter(q -> !q.isBlank());

        Set<Category> categorySet = Optional.ofNullable(categories)
                .orElse(List.of())
                .stream()
                .map(Category::new)
                .collect(Collectors.toSet());

        SortOrder sortOrder = SortOrder.from(sort);

        return new LibraryQuery(searchTerm, categorySet, sortOrder, favouriteCategory);
    }

    public enum SortOrder {
        TITLE_ASC,
        TITLE_DESC,
        OLDEST,
        NEWEST;

        public GameQuery.SortOrder toGameSortOrder() {
            return switch (this) {
                case TITLE_ASC -> GameQuery.SortOrder.TITLE_ASC;
                case TITLE_DESC -> GameQuery.SortOrder.TITLE_DESC;
                case OLDEST -> GameQuery.SortOrder.OLDEST;
                case NEWEST -> GameQuery.SortOrder.NEWEST;
            };
        }

        public static SortOrder from(String raw) {
            if (raw == null) return NEWEST;

            return switch (raw.toUpperCase()) {
                case "TITLE_ASC", "A-Z", "AZ" -> TITLE_ASC;
                case "TITLE_DESC", "Z-A", "ZA" -> TITLE_DESC;
                case "OLDEST", "DATE_ASC" -> OLDEST;
                default -> NEWEST;
            };
        }
    }

    public GameQuery toGameQuery(Set<String> favouriteIds) {
        return new GameQuery(
                searchTerm,
                categories,
                sortOrder.toGameSortOrder(),
                favouriteCategory,
                favouriteIds
        );
    }
}