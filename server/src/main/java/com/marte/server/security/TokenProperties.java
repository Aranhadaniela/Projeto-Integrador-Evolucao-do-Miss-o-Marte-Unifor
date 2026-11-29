package com.marte.server.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "marte.token")
public record TokenProperties(String secret, long ttlMinutes) {
    public Duration ttl() {
        return Duration.ofMinutes(ttlMinutes);
    }
}
