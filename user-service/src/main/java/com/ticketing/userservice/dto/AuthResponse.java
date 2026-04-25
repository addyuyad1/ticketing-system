package com.ticketing.userservice.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        UserResponse user
) {
}
