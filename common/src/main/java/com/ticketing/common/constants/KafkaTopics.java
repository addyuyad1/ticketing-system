package com.ticketing.common.constants;

public final class KafkaTopics {

    public static final String BOOKING_REQUEST_TOPIC = "booking.request.v1";
    public static final String BOOKING_REQUEST_DLT_TOPIC = "booking.request.v1.dlt";
    public static final String BOOKING_STATUS_TOPIC = "booking.status.v1";
    public static final String BOOKING_STATUS_DLT_TOPIC = "booking.status.v1.dlt";

    private KafkaTopics() {
    }
}
