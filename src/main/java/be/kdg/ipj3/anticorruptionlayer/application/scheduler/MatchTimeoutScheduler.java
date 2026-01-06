package be.kdg.ipj3.anticorruptionlayer.application.scheduler;

import be.kdg.ipj3.anticorruptionlayer.application.match.MatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MatchTimeoutScheduler {
    private static final Logger log = LoggerFactory.getLogger(MatchTimeoutScheduler.class);
    private final MatchService matchService;

    public MatchTimeoutScheduler(MatchService matchService) {
        this.matchService = matchService;
    }

    @Scheduled(fixedDelayString = "${service.match.timeout-check-interval-ms:60000}")
    public void checkTimeouts() {
        log.trace("Scheduled check for match timeouts starting...");
        try {
            matchService.processTimeouts();
        } catch (Exception e) {
            log.error("Error during scheduled match timeout check: {}", e.getMessage(), e);
        }
    }
}
