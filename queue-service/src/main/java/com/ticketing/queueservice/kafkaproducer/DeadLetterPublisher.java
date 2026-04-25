package com.ticketing.queueservice.kafkaproducer;

import com.ticketing.common.constants.KafkaTopics;
import com.ticketing.common.messaging.BookingStatusMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeadLetterPublisher {

    private final KafkaTemplate<String, BookingStatusMessage> bookingStatusKafkaTemplate;

    public void publish(BookingStatusMessage message) {
        bookingStatusKafkaTemplate.send(KafkaTopics.BOOKING_STATUS_DLT_TOPIC, message.eventId().toString(), message);
    }
}
