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
public class BookingRequestDeadLetterPublisher {

    private static final String FIFO_KEY = "booking-request-fifo";

    private final KafkaTemplate<String, BookingRequestMessage> bookingRequestKafkaTemplate;

    public void publish(BookingRequestMessage message) {
        log.error("Publishing booking {} to booking request DLT", message.bookingId());
        bookingRequestKafkaTemplate.send(KafkaTopics.BOOKING_REQUEST_DLT_TOPIC, FIFO_KEY, message);
    }
}
