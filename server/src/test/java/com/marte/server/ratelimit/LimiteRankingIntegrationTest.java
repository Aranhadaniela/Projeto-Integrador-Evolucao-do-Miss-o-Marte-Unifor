package com.marte.server.ratelimit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.SecureRandom;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:limite", "marte.ranking.limite-por-minuto=2"})
@AutoConfigureMockMvc
class LimiteRankingIntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        byte[] k = new byte[48];
        new SecureRandom().nextBytes(k);
        r.add("marte.token.secret", () -> Base64.getEncoder().encodeToString(k));
    }

    @Autowired MockMvc mvc;

    @Test
    void rankingPublicoResponde429AcimaDoLimite() throws Exception {
        mvc.perform(get("/api/ranking").with(r -> { r.setRemoteAddr("10.0.0.7"); return r; })).andExpect(status().isOk());
        mvc.perform(get("/api/ranking").with(r -> { r.setRemoteAddr("10.0.0.7"); return r; })).andExpect(status().isOk());
        mvc.perform(get("/api/ranking").with(r -> { r.setRemoteAddr("10.0.0.7"); return r; }))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.path").value("/api/ranking"));
        // Outro cliente nao e afetado.
        mvc.perform(get("/api/ranking").with(r -> { r.setRemoteAddr("10.0.0.8"); return r; })).andExpect(status().isOk());
    }
}
