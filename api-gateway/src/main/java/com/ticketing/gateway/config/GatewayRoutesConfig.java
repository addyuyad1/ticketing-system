package com.ticketing.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator routeLocator(
            RouteLocatorBuilder builder,
            @Value("${services.user-service-url}") String userServiceUrl,
            @Value("${services.event-service-url}") String eventServiceUrl,
            @Value("${services.booking-service-url}") String bookingServiceUrl
    ) {
        return builder.routes()
                .route("users", route -> route.path("/api/v1/users/**")
                        .uri(userServiceUrl))
                .route("events", route -> route.path("/api/v1/events/**")
                        .uri(eventServiceUrl))
                .route("bookings", route -> route.path("/api/v1/bookings/**")
                        .filters(filter -> filter.requestRateLimiter(config -> {
                            config.setRateLimiter(redisRateLimiter());
                            config.setKeyResolver(userKeyResolver());
                        }))
                        .uri(bookingServiceUrl))
                .build();
    }

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(40, 80, 1);
    }

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> Mono.justOrEmpty(exchange.getRequest().getHeaders().getFirst("Authorization"))
                .switchIfEmpty(Mono.justOrEmpty(exchange.getRequest().getRemoteAddress())
                        .map(address -> address.getAddress().getHostAddress()))
                .defaultIfEmpty("anonymous");
    }
}
