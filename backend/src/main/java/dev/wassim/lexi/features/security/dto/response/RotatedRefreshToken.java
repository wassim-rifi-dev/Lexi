package dev.wassim.lexi.features.security.dto.response;

public record RotatedRefreshToken(
    String email,
    String refreshToken
) {}
