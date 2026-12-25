package dev.wassim.lexi.features.user.service.impl;

import dev.wassim.lexi.features.user.service.UserService;
import dev.wassim.lexi.common.exception.UserNotFoundException;
import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.features.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with email + " + email + " not existe."));
    }

    @Override
    public boolean existUserByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsUserByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
}
