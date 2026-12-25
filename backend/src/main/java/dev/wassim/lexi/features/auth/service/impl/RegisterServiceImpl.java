package dev.wassim.lexi.features.auth.service.impl;

import dev.wassim.lexi.features.user.exception.EmailAlreadyUsedException;
import dev.wassim.lexi.features.auth.dto.request.RegisterRequestDTO;
import dev.wassim.lexi.features.auth.mapper.RegisterMapper;
import dev.wassim.lexi.features.auth.service.EmailVerificationService;
import dev.wassim.lexi.features.auth.service.RegisterService;
import dev.wassim.lexi.features.user.exception.UsernameAlreadyUsedException;
import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.features.user.model.enums.AccountStatus;
import dev.wassim.lexi.features.user.model.enums.Role;
import dev.wassim.lexi.features.user.repository.UserRepository;
import dev.wassim.lexi.features.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegisterServiceImpl implements RegisterService {
    private final UserService userService;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final RegisterMapper registerMapper;

    private final EmailVerificationService emailVerificationService;

    @Override
    public void register(RegisterRequestDTO request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userService.existUserByEmail(email)) {
            throw new EmailAlreadyUsedException("Email " + email + " is already used.");
        }

        String username = request.username().trim();

        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyUsedException("Username " + username + " is already used.");
        }

        User user = registerMapper.toEntity(request, passwordEncoder.encode(request.password()));
        user.setStatus(AccountStatus.PENDING_VERIFICATION);
        user.setRole(Role.USER);
        user.setTermsAcceptedAt(Instant.now());

        User savedUser;
        try {
            savedUser = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            if (userRepository.existsByUsername(username)) {
                throw new UsernameAlreadyUsedException("Username " + username + " is already used.");
            }
            throw new EmailAlreadyUsedException("Email " + email + " is already used.");
        }

        try {
            emailVerificationService.sendVerificationEmail(savedUser);
        } catch (Exception e) {
            log.error("Account {} created but verification email could not be sent", savedUser.getId(), e);
        }
    }
}
