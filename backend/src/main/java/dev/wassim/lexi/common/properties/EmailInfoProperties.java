package dev.wassim.lexi.common.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "lexi.email")
public record EmailInfoProperties(
    String from,
    String senderName
) {}
