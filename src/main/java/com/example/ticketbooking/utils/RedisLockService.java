package com.example.ticketbooking.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisLockService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${app.seat-lock.ttl-seconds}")
    private long lockTtlSeconds;

    private static final String SEAT_LOCK_PREFIX = "seat_lock:";

    public String getLockKey(Long showId, Long seatId) {
        return SEAT_LOCK_PREFIX + showId + ":" + seatId;
    }

    /**
     * Attempts to acquire a distributed lock using Redis SETNX (Set if Not Exists).
     */
    public boolean tryLock(Long showId, Long seatId, Long userId) {
        String key = getLockKey(showId, seatId);

        SeatLock lock = new SeatLock(userId, LocalDateTime.now().plusSeconds(lockTtlSeconds));

        // setIfAbsent is equivalent to Redis SETNX command
        // It atomically sets the key only if it doesn't exist, preventing
        // raceconditions.
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, lock, lockTtlSeconds, TimeUnit.SECONDS);

        log.debug("Lock attempt for key {}: {}", key, success);
        return Boolean.TRUE.equals(success);
    }

    public void releaseLock(Long showId, Long seatId) {
        String key = getLockKey(showId, seatId);
        redisTemplate.delete(key);
        log.debug("Released lock for key {}", key);
    }

    public boolean isLocked(Long showId, Long seatId) {
        String key = getLockKey(showId, seatId);
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public SeatLock getLock(Long showId, Long seatId) {
        String key = getLockKey(showId, seatId);
        Object value = redisTemplate.opsForValue().get(key);

        if (value instanceof SeatLock) {
            return (SeatLock) value;
        }
        return null;
    }
}
