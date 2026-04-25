package com.ticketing.queueservice.kafkaconsumer;

import com.ticketing.common.constants.KafkaTopics;
import com.ticketing.common.messaging.BookingStatusMessage;
import com.ticketing.queueservice.kafkaproducer.DeadLetterPublisher;
import com.ticketing.queueservice.service.NotificationRelayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingStatusConsumer {

    private final NotificationRelayService notificationRelayService;
    private final DeadLetterPublisher deadLetterPublisher;

    @KafkaListener(topics = KafkaTopics.BOOKING_STATUS_TOPIC, groupId = "${spring.kafka.consumer.group-id}")
    public void consume(BookingStatusMessage message) {
        try {
            notificationRelayService.relay(message);
            log.info("Notification relayed for booking {}", message.bookingId());
        } catch (Exception exception) {
            log.error("Notification relay failed for booking {}", message.bookingId(), exception);
            deadLetterPublisher.publish(message);
        }
    }
}
