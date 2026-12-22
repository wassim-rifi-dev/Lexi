package dev.wassim.lexi.features.security.service.impl;

import dev.wassim.lexi.features.user.exception.InactiveUserException;
import dev.wassim.lexi.features.security.dto.response.RotatedRefreshTokenResponse;
import dev.wassim.lexi.features.security.exception.InvalidRefreshTokenException;
import dev.wassim.lexi.features.security.model.RefreshToken;
import dev.wassim.lexi.features.security.properties.SecurityProperties;
import dev.wassim.lexi.features.security.repository.RefreshTokenRepository;
import dev.wassim.lexi.features.security.service.RefreshTokenService;
import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.features.user.model.enums.AccountStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final SecurityProperties securityProperties;

    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    @Transactional
    public String createRefreshToken(User user) {
        byte[] randomBytes = new byte[32];

        new SecureRandom().nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new InactiveUserException("User with email " + user.getEmail() + " is inactive: ");
        }

        Instant now = Instant.now();
        RefreshToken refreshToken = RefreshToken.builder()
                .tokenHash(hashToken(rawToken))
                .user(user)
                .createdAt(now)
                .expiresAt(now.plus(securityProperties.refreshTokenTtl()))
                .revoked(false)
                .revokedAt(null)
                .build();

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Override
    @Transactional
    public RotatedRefreshTokenResponse verifyAndRotateRefreshToken(String rawToken) {
        String hashedToken = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(hashedToken)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token."));

        if (refreshToken.isRevoked() || refreshToken.isExpired()) {
            throw new InvalidRefreshTokenException("Refresh token has been revoked or expired.");
        }

        User user = refreshToken.getUser();

        Instant now = Instant.now();

        refreshToken.setRevoked(true);
        refreshToken.setRevokedAt(now);

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new InactiveUserException("User with email " + user.getEmail() + " is inactive: ");
        }

        return new RotatedRefreshTokenResponse(user.getEmail() , createRefreshToken(user));
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
