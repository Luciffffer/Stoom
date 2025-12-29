package be.kdg.ipj3.platform.backend.game.library.application;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;


public record LibraryQuery(
        Optional<String> searchTerm,
        Set<Category> categories,
        SortOrder sortOrder,
        boolean favouriteCategory
) {
    public enum SortOrder {
        TITLE_ASC,
        TITLE_DESC,
        NEWEST,
        OLDEST
    }

    public LibraryQuery {
        searchTerm = searchTerm == null ? Optional.empty() : searchTerm;
        categories = categories == null ? Collections.emptySet() : categories;
        sortOrder = sortOrder == null ? SortOrder.NEWEST : sortOrder;
        favouriteCategory = favouriteCategory;
    }
}