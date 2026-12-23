package dev.wassim.lexi.features.auth.service.impl;

import dev.wassim.lexi.features.auth.properties.EmailVerificationProperties;
import dev.wassim.lexi.features.auth.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {
    private final EmailVerificationProperties emailVerificationProperties;

    private String generateToken() {
        SecureRandom random = new SecureRandom();

        String chars = emailVerificationProperties.tokenChars();

        int length = emailVerificationProperties.tokenLength();

        StringBuilder token = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            token.append(chars.charAt(random.nextInt(chars.length())));
        }

        return token.toString();
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
