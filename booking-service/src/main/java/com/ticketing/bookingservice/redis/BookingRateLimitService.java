package com.ticketing.bookingservice.redis;

import com.ticketing.common.constants.RedisKeys;
import com.ticketing.common.exceptions.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingRateLimitService {

    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final StringRedisTemplate stringRedisTemplate;

    @Value("${booking.rate-limit.max-requests-per-minute}")
    private long maxRequestsPerMinute;

    public void validate(UUID userId) {
        String key = RedisKeys.BOOKING_RATE_LIMIT_PREFIX + userId;
        Long currentCount = stringRedisTemplate.opsForValue().increment(key);
        if (currentCount != null && currentCount == 1) {
            stringRedisTemplate.expire(key, WINDOW);
        }

        if (currentCount != null && currentCount > maxRequestsPerMinute) {
            log.warn("Rate limit exceeded for user {} count {}", userId, currentCount);
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, "BOOKING_RATE_LIMIT_EXCEEDED",
                    "Too many booking requests for this user");
        }
    }
}
