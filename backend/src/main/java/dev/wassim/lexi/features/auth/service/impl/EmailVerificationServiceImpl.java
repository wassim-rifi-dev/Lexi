package dev.wassim.lexi.features.auth.service.impl;

import dev.wassim.lexi.common.properties.AppProperties;
import dev.wassim.lexi.common.service.EmailService;
import dev.wassim.lexi.features.auth.dto.request.ResendVerificationRequestDTO;
import dev.wassim.lexi.features.auth.dto.request.VerifyEmailRequestDTO;
import dev.wassim.lexi.features.auth.model.entity.EmailVerificationToken;
import dev.wassim.lexi.features.auth.properties.EmailVerificationProperties;
import dev.wassim.lexi.features.auth.repository.EmailVerificationTokenRepository;
import dev.wassim.lexi.features.auth.service.EmailVerificationService;
import dev.wassim.lexi.features.auth.exception.InvalidVerificationTokenException;
import dev.wassim.lexi.features.user.model.entity.User;
import dev.wassim.lexi.features.user.model.enums.AccountStatus;
import dev.wassim.lexi.features.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {
    private final EmailVerificationProperties emailVerificationProperties;

    private final AppProperties appProperties;

    private final EmailVerificationTokenRepository tokenRepository;

    private final EmailService emailService;

    private final UserRepository userRepository;

    @Override
    @Transactional
    public void sendVerificationEmail(User user) {
        tokenRepository.deleteByUser(user);

        String rawToken = generateToken();

        EmailVerificationToken emailVerificationToken = EmailVerificationToken.builder()
            .user(user)
            .tokenHash(hashToken(rawToken))
            .expiresAt(Instant.now().plus(emailVerificationProperties.tokenTtl()))
            .build();

        tokenRepository.save(emailVerificationToken);

        emailService.sendEmail(
                user.getEmail(),
                "Vérifiez votre adresse email",
                buildVerifyEmailBody(user, rawToken)
        );
    }

    @Override
    @Transactional
    public void resendVerificationEmail(ResendVerificationRequestDTO requestDTO) {
        String email = requestDTO.email().trim().toLowerCase(Locale.ROOT);

        // Réponse identique dans tous les cas : ne révèle pas si l'email existe.
        userRepository.findByEmail(email)
                .filter(user -> user.getStatus() == AccountStatus.PENDING_VERIFICATION)
                .filter(user -> tokenRepository.findByUser(user)
                        .map(t -> !t.getCreatedAt().plus(emailVerificationProperties.resendCooldown()).isAfter(Instant.now()))
                        .orElse(true))
                .ifPresent(this::sendVerificationEmail);
    }

    @Override
    @Transactional
    public void verifyEmail(VerifyEmailRequestDTO requestDTO) {
        String hashedToken = hashToken(requestDTO.token());

        EmailVerificationToken emailVerificationToken = tokenRepository.findByTokenHash(hashedToken)
            .filter(t -> !t.isExpired())
            .filter(t -> t.getUser().getStatus() == AccountStatus.PENDING_VERIFICATION)
            .orElseThrow(() -> new InvalidVerificationTokenException("Verification token is invalid"));

        User user = emailVerificationToken.getUser();

        user.setStatus(AccountStatus.ACTIVE);
        userRepository.save(user);

        tokenRepository.deleteByUser(user);

        sendEmailVerifiedConfirmation(user);
    }

    private void sendEmailVerifiedConfirmation(User user) {
        emailService.sendEmail(
                user.getEmail(),
                "Votre email est vérifié",
                """
                Bonjour %s,

                Votre adresse email a été vérifiée avec succès.
                Votre compte est maintenant actif.

                Connectez-vous ici : %s
                """.formatted(
                user.getFirstName(),
                appProperties.url() + emailVerificationProperties.loginPath()
        )
        );
    }

    private String buildVerifyEmailBody(User user, String rawToken) {
        return """
                Bonjour %s,

                Votre code de vérification est : %s

                Il expire dans %d minutes.

                Vérifiez votre email ici : %s
                """.formatted(
                user.getFirstName(),
                rawToken,
                emailVerificationProperties.tokenTtl().toMinutes(),
                appProperties.url() + emailVerificationProperties.verifyEmailPath()
        );
    }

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
