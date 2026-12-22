package dev.wassim.lexi.features.security.dto.response;

public record RotatedRefreshTokenResponse (
    String email,
    String refreshToken
) {}
