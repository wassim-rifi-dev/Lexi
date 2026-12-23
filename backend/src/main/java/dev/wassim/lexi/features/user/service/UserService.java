package dev.wassim.lexi.features.user.service;

import dev.wassim.lexi.features.user.model.entity.User;

public interface UserService {
    User getUserByEmail(String email);
}
