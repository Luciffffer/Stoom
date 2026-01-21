package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Embeddable
public class JpaGameImageAssetsEmbeddable {

    @Column(name = "cover_path", nullable = false)
    private String coverImagePath;

    @Column(name = "banner_path", nullable = false)
    private String bannerImagePath;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "game_screenshots",
            joinColumns = @JoinColumn(name = "id")
    )
    @Column(name = "screenshot_path")
    private List<String> screenshotPaths = new ArrayList<>();

    protected JpaGameImageAssetsEmbeddable() { } // For JPA

    public JpaGameImageAssetsEmbeddable(
            final String coverImagePath,
            final String bannerImagePath,
            final List<String> screenshotPaths
    ) {
        this.coverImagePath = coverImagePath;
        this.bannerImagePath = bannerImagePath;
        this.screenshotPaths = screenshotPaths != null ? screenshotPaths : new ArrayList<>();
    }

    public GameInformation.ImageAssets toDomain() {
        return new GameInformation.ImageAssets(
                this.coverImagePath,
                this.bannerImagePath,
                this.screenshotPaths
        );
    }

    public static JpaGameImageAssetsEmbeddable fromDomain(final GameInformation.ImageAssets imageAssets) {
        return new JpaGameImageAssetsEmbeddable(
                imageAssets.coverImagePath(),
                imageAssets.bannerImagePath(),
                imageAssets.screenshotPaths()
        );
    }

}
