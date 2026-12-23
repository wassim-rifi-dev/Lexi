package dev.wassim.lexi.common.config;

import dev.wassim.lexi.common.properties.EmailInfoProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(EmailInfoProperties.class)
public class EmailConfig {
}
