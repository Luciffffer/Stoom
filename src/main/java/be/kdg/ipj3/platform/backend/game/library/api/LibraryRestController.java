package be.kdg.ipj3.platform.backend.game.library.api;


import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameQuery;
import be.kdg.ipj3.platform.backend.game.library.application.LibraryQuery;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.library.application.LibraryQueryService;
import be.kdg.ipj3.platform.backend.game.order.application.dtos.OrderDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/library")
public class LibraryRestController {

    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final LibraryQueryService libraryQueryService;

    public LibraryRestController(AuthenticatedUserProvider authenticatedUserProvider, LibraryQueryService libraryQueryService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        
        this.libraryQueryService = libraryQueryService;
    }

    @GetMapping("/games")
    public List<GameDto> searchLibrary(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) List<String> category,
            @RequestParam(defaultValue = "NEWEST") String sort,
            @RequestParam(required = false) boolean favouriteCategory
    ) {
        final UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());

        LibraryQuery libraryQuery = LibraryQuery.fromRequest(query, category, sort, favouriteCategory);

        return libraryQueryService.getUserLibrary(authenticatedUserId, libraryQuery);
    }
}
