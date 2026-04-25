package com.ticketing.bookingservice.kafka;

import com.ticketing.bookingservice.service.BookingOrchestratorService;
import com.ticketing.common.constants.KafkaTopics;
import com.ticketing.common.messaging.BookingRequestMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingRequestConsumer {

    private final BookingOrchestratorService bookingOrchestratorService;

    @KafkaListener(
            topics = KafkaTopics.BOOKING_REQUEST_TOPIC,
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "bookingRequestKafkaListenerContainerFactory"
    )
    public void consume(BookingRequestMessage message) {
        log.info("Consuming booking request {}", message.bookingId());
        bookingOrchestratorService.processQueuedBooking(message);
    }
}
