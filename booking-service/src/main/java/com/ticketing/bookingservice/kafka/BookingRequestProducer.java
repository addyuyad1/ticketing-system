package com.ticketing.bookingservice.kafka;

import com.ticketing.common.constants.KafkaTopics;
import com.ticketing.common.messaging.BookingRequestMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingRequestProducer {

    private static final String FIFO_KEY = "booking-request-fifo";

    private final KafkaTemplate<String, BookingRequestMessage> bookingRequestKafkaTemplate;

    public void publish(BookingRequestMessage message) {
        log.info("Publishing booking request {} for seat {}", message.bookingId(), message.seatId());
        bookingRequestKafkaTemplate.send(KafkaTopics.BOOKING_REQUEST_TOPIC, FIFO_KEY, message).join();
    }
}
