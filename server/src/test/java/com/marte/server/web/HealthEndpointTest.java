package com.marte.server.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:health")
class HealthEndpointTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        byte[] k = new byte[48];
        new SecureRandom().nextBytes(k);
        r.add("marte.token.secret", () -> Base64.getEncoder().encodeToString(k));
    }

    @Autowired
    TestRestTemplate rest;

    @Test
    void healthResponde_semDetalhes() {
        ResponseEntity<String> r = rest.getForEntity("/actuator/health", String.class);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertTrue(r.getBody().contains("\"UP\""));
        assertTrue(!r.getBody().contains("db"), "nao deve expor componentes");
    }

    @Test
    void outrosEndpointsDoActuatorNaoSaoExpostos() {
        assertEquals(HttpStatus.NOT_FOUND,
                rest.getForEntity("/actuator/env", String.class).getStatusCode());
    }
}
