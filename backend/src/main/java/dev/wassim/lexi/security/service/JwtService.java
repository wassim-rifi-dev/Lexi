package dev.wassim.lexi.common.service;

import dev.wassim.lexi.features.user.model.entity.User;

public interface JwtService {
    public String generateAccessToken(User user);
}
