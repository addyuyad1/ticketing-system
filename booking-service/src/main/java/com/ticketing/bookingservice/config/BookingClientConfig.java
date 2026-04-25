package com.ticketing.bookingservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class BookingClientConfig {

    @Bean
    public RestClient eventServiceRestClient(
            RestClient.Builder builder,
            @Value("${services.event-service-url}") String eventServiceUrl
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout((int) Duration.ofSeconds(2).toMillis());
        requestFactory.setReadTimeout((int) Duration.ofSeconds(3).toMillis());
        return builder.baseUrl(eventServiceUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
