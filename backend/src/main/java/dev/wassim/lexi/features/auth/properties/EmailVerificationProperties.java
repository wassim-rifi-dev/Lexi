package dev.wassim.lexi.features.auth.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "lexi.email-verification")
public record EmailVerificationProperties(
        String tokenChars,
        int tokenLength,
        Duration tokenTtl,
        Duration resendCooldown,
        String verifyEmailPath,
        String loginPath
) {}
