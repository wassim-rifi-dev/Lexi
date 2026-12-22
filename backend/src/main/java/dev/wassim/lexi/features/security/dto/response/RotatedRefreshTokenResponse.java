package dev.wassim.lexi.security.dto.response;

public record RotatedRefreshTokenResponse (
    String email,
    String refreshToken
) {}
