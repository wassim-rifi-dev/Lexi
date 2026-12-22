package dev.wassim.lexi.security.service;

import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.security.dto.response.RotatedRefreshTokenResponse;

public interface RefreshTokenService {
    public String createRefreshToken(User user);

    public RotatedRefreshTokenResponse verifyAndRotateRefreshToken(String rawToken);
}
