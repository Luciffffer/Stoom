package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.idempotency;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class RedisIdempotencyStore implements IdempotencyStore {

    private final StringRedisTemplate stringRedisTemplate;
    private static final Duration TTL = Duration.ofMinutes(1); // Time to live

    public RedisIdempotencyStore(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public Optional<String> get(String key) {
        String value = stringRedisTemplate.opsForValue().get(key);
        return Optional.ofNullable(value);
    }

    @Override
    public void put(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value, TTL);
    }

}
