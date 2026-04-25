package com.ticketing.common.constants;

public final class RedisKeys {

    public static final String BOOKING_IDEMPOTENCY_PREFIX = "booking:inflight:";
    public static final String SEAT_LOCK_PREFIX = "seat:";
    public static final String BOOKING_RATE_LIMIT_PREFIX = "booking:rate:";
    public static final String RATE_LIMIT_PREFIX = "gateway:rate:";

    private RedisKeys() {
    }
}
