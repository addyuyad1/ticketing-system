package com.ticketing.bookingservice.config;

import com.ticketing.bookingservice.kafka.BookingRequestDeadLetterPublisher;
import com.ticketing.bookingservice.service.BookingOrchestratorService;
import com.ticketing.common.exceptions.ConflictException;
import com.ticketing.common.exceptions.ResourceNotFoundException;
import com.ticketing.common.messaging.BookingRequestMessage;
import com.ticketing.common.messaging.BookingStatusMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.RetryListener;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Configuration
public class KafkaConfig {

    @Bean
    public ProducerFactory<String, BookingRequestMessage> bookingRequestProducerFactory(KafkaProperties kafkaProperties) {
        Map<String, Object> properties = new HashMap<>(kafkaProperties.buildProducerProperties());
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        properties.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(properties);
    }

    @Bean
    public KafkaTemplate<String, BookingRequestMessage> bookingRequestKafkaTemplate(
            ProducerFactory<String, BookingRequestMessage> bookingRequestProducerFactory
    ) {
        return new KafkaTemplate<>(bookingRequestProducerFactory);
    }

    @Bean
    public ProducerFactory<String, BookingStatusMessage> bookingStatusProducerFactory(KafkaProperties kafkaProperties) {
        Map<String, Object> properties = new HashMap<>(kafkaProperties.buildProducerProperties());
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        properties.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(properties);
    }

    @Bean
    public KafkaTemplate<String, BookingStatusMessage> bookingStatusKafkaTemplate(
            ProducerFactory<String, BookingStatusMessage> bookingStatusProducerFactory
    ) {
        return new KafkaTemplate<>(bookingStatusProducerFactory);
    }

    @Bean
    public ConsumerFactory<String, BookingRequestMessage> bookingRequestConsumerFactory(KafkaProperties kafkaProperties) {
        Map<String, Object> properties = new HashMap<>(kafkaProperties.buildConsumerProperties());
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        properties.put(JsonDeserializer.TRUSTED_PACKAGES, "com.ticketing.common.messaging");
        properties.put(JsonDeserializer.VALUE_DEFAULT_TYPE, BookingRequestMessage.class.getName());
        properties.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaConsumerFactory<>(properties);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, BookingRequestMessage> bookingRequestKafkaListenerContainerFactory(
            ConsumerFactory<String, BookingRequestMessage> bookingRequestConsumerFactory,
            DefaultErrorHandler bookingRequestErrorHandler
    ) {
        ConcurrentKafkaListenerContainerFactory<String, BookingRequestMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(bookingRequestConsumerFactory);
        factory.setConcurrency(1);
        factory.setCommonErrorHandler(bookingRequestErrorHandler);
        return factory;
    }

    @Bean
    public DefaultErrorHandler bookingRequestErrorHandler(
            BookingRequestDeadLetterPublisher bookingRequestDeadLetterPublisher,
            BookingOrchestratorService bookingOrchestratorService,
            @Value("${booking.processing.retry-attempts}") long retryAttempts,
            @Value("${booking.processing.retry-backoff-ms}") long retryBackoffMs
    ) {
        DefaultErrorHandler errorHandler = new DefaultErrorHandler((record, exception) -> {
            if (record.value() instanceof BookingRequestMessage message) {
                log.error("Booking {} exhausted retries, routing to DLT", message.bookingId(), exception);
                bookingOrchestratorService.handleExhaustedRetries(message, exception);
                bookingRequestDeadLetterPublisher.publish(message);
            }
        }, new FixedBackOff(retryBackoffMs, retryAttempts));

        errorHandler.addNotRetryableExceptions(ConflictException.class, ResourceNotFoundException.class);
        errorHandler.setRetryListeners(new RetryListener() {
            @Override
            public void failedDelivery(org.apache.kafka.clients.consumer.ConsumerRecord<?, ?> record, Exception exception, int deliveryAttempt) {
                if (record.value() instanceof BookingRequestMessage message) {
                    log.warn("Retrying booking {} attempt {}", message.bookingId(), deliveryAttempt, exception);
                }
            }
        });
        return errorHandler;
    }
}
