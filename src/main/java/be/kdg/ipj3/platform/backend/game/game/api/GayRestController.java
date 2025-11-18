package be.kdg.ipj3.platform.backend.game.game.api;

import be.kdg.ipj3.platform.backend.game.game.application.GayService;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GayRestController {

    private final GayService gays;

    public GayRestController(GayService gays) {
        this.gays = gays;
    }

}
