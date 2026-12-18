package dev.wassim.lexi.security.service;

import dev.wassim.lexi.features.user.model.entity.User;

public interface JwtService {
    public String generateAccessToken(User user);
}
