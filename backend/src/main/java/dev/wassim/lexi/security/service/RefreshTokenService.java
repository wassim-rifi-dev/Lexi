package dev.wassim.lexi.security.service;

import dev.wassim.lexi.features.user.model.entity.User;

public interface RefreshTokenService {
    public String createRefreshToken(User user);
}
