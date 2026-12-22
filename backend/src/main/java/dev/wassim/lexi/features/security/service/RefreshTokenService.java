package dev.wassim.lexi.features.security.service;

import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.features.security.dto.response.RotatedRefreshTokenResponse;

public interface RefreshTokenService {
    public String createRefreshToken(User user);

    public RotatedRefreshTokenResponse verifyAndRotateRefreshToken(String rawToken);
}
