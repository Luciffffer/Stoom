package be.kdg.ipj3.chess.backend.infrastructure.timer;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.timeout.TimeOut;
import be.kdg.ipj3.chess.backend.domain.timeout.TimeOutScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RedisTimeOutScheduler implements TimeOutScheduler {

    public static final String TIMEOUT_KEY = "blitz-chess:timeout";
    private static final Logger log = LoggerFactory.getLogger(RedisTimeOutScheduler.class);

    private final StringRedisTemplate redisTemplate;

    public RedisTimeOutScheduler(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void schedule(TimeOut timeOut) {
        log.info("Scheduling timeout for match {} at {}", timeOut.matchId().value(), timeOut.timeOutAt());
        redisTemplate.opsForZSet().add(
                TIMEOUT_KEY,
                timeOut.matchId().value().toString(),
                timeOut.timeOutAt().toEpochMilli()
        );
    }

    @Override
    public void cancel(MatchId matchId) {
        log.info("Cancelling timeout for match {}", matchId.value());
        redisTemplate.opsForZSet().remove(TIMEOUT_KEY, matchId.value().toString());
    }
}
