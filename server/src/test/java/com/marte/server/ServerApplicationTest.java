package com.marte.server;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;

import java.util.Base64;
import java.security.SecureRandom;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:smoke")
class ServerApplicationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        byte[] k = new byte[48];
        new SecureRandom().nextBytes(k);
        r.add("marte.token.secret", () -> Base64.getEncoder().encodeToString(k));
    }

    @Test
    void contextLoads() {
    }
}
