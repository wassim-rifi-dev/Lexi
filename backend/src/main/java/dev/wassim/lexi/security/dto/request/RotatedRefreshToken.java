package dev.wassim.lexi.security.dto.request;

public record RotatedRefreshToken(
    String email,
    String refreshToken
) {}
