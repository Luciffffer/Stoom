package be.kdg.ipj3.platform.backend.game.library.api;


import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.game.library.application.LibraryQuery;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.library.application.LibraryQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
