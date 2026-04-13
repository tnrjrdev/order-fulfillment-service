package com.portfolio.orderfulfillment.api.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresInMinutes) {
}
