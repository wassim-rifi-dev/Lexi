package dev.wassim.lexi.features.security.service;

import dev.wassim.lexi.features.user.model.entity.User;

public interface JwtService {
    public String generateAccessToken(User user);
}
