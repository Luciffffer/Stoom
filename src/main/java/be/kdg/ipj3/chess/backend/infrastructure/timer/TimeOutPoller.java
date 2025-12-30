package be.kdg.ipj3.chess.backend.infrastructure.timer;

import be.kdg.ipj3.chess.backend.application.applicationevents.MatchTimeoutDetectedEvent;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;

import static be.kdg.ipj3.chess.backend.infrastructure.timer.RedisTimeOutScheduler.TIMEOUT_KEY;

@Component
public class TimeOutPoller {

    private static final Logger log = LoggerFactory.getLogger(TimeOutPoller.class);

    // Atomically find 1 item where score <= now, remove it, and return it.
    private static final String LUA_POP_EXPIRED =
            "local val = redis.call('zrangebyscore', KEYS[1], 0, ARGV[1], 'LIMIT', 0, 1) " +
                    "if #val > 0 then " +
                    "    redis.call('zrem', KEYS[1], val[1]) " +
                    "    return val[1] " +
                    "else " +
                    "    return nil " +
                    "end";

    private final StringRedisTemplate redisTemplate;
    private final ApplicationEventPublisher eventPublisher;
    private final DefaultRedisScript<String> popScript;

    public TimeOutPoller(
            final StringRedisTemplate redisTemplate,
            final ApplicationEventPublisher eventPublisher
    ) {
        this.redisTemplate = redisTemplate;
        this.eventPublisher = eventPublisher;
        this.popScript = new DefaultRedisScript<>(LUA_POP_EXPIRED, String.class);
    }

    @Scheduled(fixedDelay = 500) // every 500 ms
    public void pollForExpiredTimeouts() {
        long now = System.currentTimeMillis();

        while (true) {
            // Try to pop one expired match
            String expiredMatchIdStr = redisTemplate.execute(
                    popScript,
                    Collections.singletonList(TIMEOUT_KEY),
                    String.valueOf(now)
            );

            //noinspection ConstantConditions
            if (expiredMatchIdStr == null) {
                break; // No more expired timers found
            }

            log.info("Timeout triggered for Match ID: {}", expiredMatchIdStr);

            try {
                MatchId matchId = new MatchId(UUID.fromString(expiredMatchIdStr));
                eventPublisher.publishEvent(new MatchTimeoutDetectedEvent(matchId));
            } catch (Exception e) {
                log.error("Failed to parse MatchID from redis: {}", expiredMatchIdStr, e);
            }
        }
    }

}
