package dev.wassim.lexi.common.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "lexi")
public record AppProperties(String url) {}
