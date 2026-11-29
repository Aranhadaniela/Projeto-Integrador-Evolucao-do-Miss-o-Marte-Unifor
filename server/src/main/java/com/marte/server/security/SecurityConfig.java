package com.marte.server.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(TokenProperties.class)
public class SecurityConfig {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
