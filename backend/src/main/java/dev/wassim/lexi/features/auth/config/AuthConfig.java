package dev.wassim.lexi.features.auth.config;

import dev.wassim.lexi.features.auth.properties.EmailVerificationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(EmailVerificationProperties.class)
public class AuthConfig {
}
