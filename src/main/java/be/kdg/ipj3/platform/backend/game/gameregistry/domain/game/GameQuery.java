package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import javax.swing.*;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

public record GameQuery(
        Optional<String> searchTerm,
        Set<Category> categories,
        SortOrder sortOrder,
        boolean favouriteCategory,
        Set<String> favouriteGameIds
) {
    public enum SortOrder {
        TITLE_ASC,
        TITLE_DESC,
        NEWEST,
        OLDEST
    }

    public GameQuery {
        searchTerm = searchTerm == null ? Optional.empty() : searchTerm;
        categories = categories == null ? Collections.emptySet() : categories;
        sortOrder = sortOrder == null ? SortOrder.NEWEST : sortOrder;
        favouriteCategory = favouriteCategory;
        favouriteGameIds = favouriteGameIds == null ? Collections.emptySet() : favouriteGameIds;
    }
}
