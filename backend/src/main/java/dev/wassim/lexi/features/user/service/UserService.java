package dev.wassim.lexi.features.user.service;

import dev.wassim.lexi.features.user.model.entity.User;

public interface UserService {
    public User getUserByEmail(String email);

    public boolean existUserByEmail(String email);
}
